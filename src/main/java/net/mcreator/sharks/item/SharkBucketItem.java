package net.mcreator.sharks.item;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.mcreator.sharks.procedures.SharkFeedingProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Bucket holding one of the small sharks or fish. Placement follows vanilla fish buckets: it goes
 * through the water bucket, so spawn protection, waterlogging and the Nether all behave as players
 * expect, and the animal keeps its health, name, texture and owner.
 */
public class SharkBucketItem extends Item {
   private static final String DATA_KEY = "SharkData";
   private final Supplier<? extends EntityType<? extends Mob>> type;

   public SharkBucketItem(Supplier<? extends EntityType<? extends Mob>> type, Properties properties) {
      super(properties.stacksTo(1).rarity(Rarity.COMMON).craftRemainder(Items.WATER_BUCKET));
      this.type = type;
   }

   /** Scoops {@code mob} up if the player holds a water bucket in either hand. Server side only. */
   public static boolean pickUp(Mob mob, Player player, Item bucket) {
      if (!(mob.level() instanceof ServerLevel level) || !mob.isAlive() || mob.isBaby()) {
         return false;
      }
      InteractionHand hand = player.getMainHandItem().is(Items.WATER_BUCKET) ? InteractionHand.MAIN_HAND
         : player.getOffhandItem().is(Items.WATER_BUCKET) ? InteractionHand.OFF_HAND : null;
      if (hand == null || mob instanceof TamableAnimal tamable && tamable.isTame() && !tamable.isOwnedBy(player)) {
         return false;
      }
      ItemStack filled = new ItemStack(bucket);
      saveTo(mob, filled);
      player.swing(hand, true);
      player.setItemInHand(hand, ItemUtils.createFilledResult(player.getItemInHand(hand), player, filled, false));
      level.playSound(null, mob.blockPosition(), SoundEvents.BUCKET_FILL_FISH, SoundSource.NEUTRAL, 1.0F, 1.0F);
      mob.discard();
      if (player instanceof ServerPlayer serverPlayer) {
         SharkFeedingProcedure.award(serverPlayer, "minecraft:husbandry/tactical_fishing");
      }
      return true;
   }

   private static void saveTo(Mob mob, ItemStack stack) {
      if (mob.hasCustomName()) {
         stack.set(DataComponents.CUSTOM_NAME, mob.getCustomName());
      }
      CompoundTag saved = saveWithoutId(mob);
      CompoundTag kept = new CompoundTag();
      kept.putFloat("Health", mob.getHealth());
      for (String key : new String[]{"Texture", "Owner", "Sitting", "Age"}) {
         if (saved.contains(key)) {
            kept.put(key, saved.get(key).copy());
         }
      }
      CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put(DATA_KEY, kept));
   }

   private void loadFrom(ItemStack stack, Mob mob) {
      CompoundTag data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      CompoundTag kept = data.getCompoundOrEmpty(DATA_KEY);
      if (!kept.isEmpty()) {
         CompoundTag full = saveWithoutId(mob);
         full.merge(kept);
         mob.load(TagValueInput.create(ProblemReporter.DISCARDING, mob.registryAccess(), full));
      } else {
         // Buckets filled by 1.4.1 and older.
         float health = (float)data.getDoubleOr("health", 0.0);
         if (health > 0.0F) {
            mob.setHealth(health);
         }
      }
      Component name = stack.get(DataComponents.CUSTOM_NAME);
      // 1.4.1 and older named every bucket after the species, which is not a name the player gave.
      if (name != null && !name.getString().equals(mob.getType().getDescription().getString())) {
         mob.setCustomName(name);
      }
      mob.setPersistenceRequired();
   }

   private static CompoundTag saveWithoutId(Mob mob) {
      TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, mob.registryAccess());
      mob.saveWithoutId(output);
      return output.buildResult();
   }

   private void release(ServerLevel level, ItemStack stack, BlockPos pos, @Nullable Player player) {
      Mob mob = this.type.get().create(level, null, pos, EntitySpawnReason.BUCKET, true, false);
      if (mob == null) {
         return;
      }
      this.loadFrom(stack, mob);
      level.addFreshEntityWithPassengers(mob);
      level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
      if (hit.getType() != HitResult.Type.BLOCK) {
         return InteractionResult.PASS;
      }
      BlockPos clicked = hit.getBlockPos();
      Direction face = hit.getDirection();
      BlockPos beside = clicked.relative(face);
      if (!level.mayInteract(player, clicked) || !player.mayUseItemAt(beside, face, stack)) {
         return InteractionResult.FAIL;
      }
      BlockState state = level.getBlockState(clicked);
      BlockPos target = state.getBlock() instanceof LiquidBlockContainer container
         && container.canPlaceLiquid(player, level, clicked, state, Fluids.WATER) ? clicked : beside;
      if (!((BucketItem)Items.WATER_BUCKET).emptyContents(player, level, target, hit, stack)) {
         return InteractionResult.FAIL;
      }
      if (level instanceof ServerLevel serverLevel) {
         this.release(serverLevel, stack, target, player);
      }
      player.awardStat(Stats.ITEM_USED.get(this));
      return InteractionResult.SUCCESS.heldItemTransformedTo(BucketItem.getEmptySuccessItem(stack, player));
   }

   /** Lets dispensers empty the bucket, as they do for vanilla fish buckets. */
   public void registerDispenserBehavior() {
      DispenserBlock.registerBehavior(this, new DefaultDispenseItemBehavior() {
         @Override
         protected ItemStack execute(BlockSource source, ItemStack stack) {
            BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
            if (!((BucketItem)Items.WATER_BUCKET).emptyContents(null, source.level(), pos, null, stack)) {
               return super.execute(source, stack);
            }
            SharkBucketItem.this.release(source.level(), stack, pos, null);
            return this.consumeWithRemainder(source, stack, new ItemStack(Items.BUCKET));
         }
      });
   }
}
