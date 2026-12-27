package com.dwurdy.sharks.item;

import com.dwurdy.sharks.client.renderer.TranslucentItemRenderer;
import com.dwurdy.sharks.effect.Wounds;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ForgeMod;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A long spear. Its stab is in {@link Wounds#stabWithSpetum}. Held back for half a second and let go, it lunges at
 * everyone in front, or dashes like a trident if it has Riptide and the bearer is wet.
 */
public class SpetumItem extends Item implements GeoItem {
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("1");
   private static final int USE_DURATION_TICKS = 72_000;
   private static final int WINDUP_TICKS = 10;
   private static final int SPIN_TICKS = 20;
   private static final double LUNGE_SPEED = 0.8;
   private static final float LUNGE_DAMAGE_FACTOR = 1.25F;
   private static final double EXTRA_REACH = 2.5;
   private static final UUID REACH_UUID = UUID.fromString("5d0c2b1a-7f0e-4a51-9f3c-2f6f7a1c8e34");
   /** Made when first asked for: the reach is not registered yet when the item is made. */
   private final Supplier<Multimap<Attribute, AttributeModifier>> attributes = Suppliers.memoize(() -> ImmutableMultimap.of(
      Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Item modifier", 8.0, AttributeModifier.Operation.ADDITION),
      Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Item modifier", -2.4, AttributeModifier.Operation.ADDITION),
      ForgeMod.ENTITY_REACH.get(), new AttributeModifier(REACH_UUID, "Spetum reach", EXTRA_REACH, AttributeModifier.Operation.ADDITION)));
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public SpetumItem() {
      super(new Properties().durability(750).rarity(Rarity.UNCOMMON));
   }

   @Override
   public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
      return slot == EquipmentSlot.MAINHAND ? this.attributes.get() : super.getDefaultAttributeModifiers(slot);
   }

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
      stack.hurtAndBreak(1, attacker, broken -> broken.broadcastBreakEvent(EquipmentSlot.MAINHAND));
      Wounds.stabWithSpetum(victim, attacker);
      return true;
   }

   @Override
   public int getUseDuration(ItemStack stack) {
      return USE_DURATION_TICKS;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack spetum = player.getItemInHand(hand);
      if (isAboutToBreak(spetum)) {
         return InteractionResultHolder.fail(spetum);
      }
      player.startUsingItem(hand);
      return InteractionResultHolder.consume(spetum);
   }

   /** Like a trident, it does not lunge or dash itself to pieces. */
   private static boolean isAboutToBreak(ItemStack spetum) {
      return spetum.getDamageValue() >= spetum.getMaxDamage() - 1;
   }

   @Override
   public void releaseUsing(ItemStack spetum, Level level, LivingEntity user, int ticksLeft) {
      // The server knows the settings, and tells the player's client how it moves.
      if (!(user instanceof ServerPlayer player) || USE_DURATION_TICKS - ticksLeft < WINDUP_TICKS || isAboutToBreak(spetum)
         || !DwurdySharksConfig.SPETUM_LUNGE_ENABLED.get()) {
         return;
      }
      int riptide = EnchantmentHelper.getRiptide(spetum);
      if (riptide > 0 && player.isInWaterOrRain()) {
         dash(player, riptide);
      } else {
         lunge(player, spetum);
      }
      player.hurtMarked = true;
      spetum.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(player.getUsedItemHand()));
      player.awardStat(Stats.ITEM_USED.get(this));
      player.getCooldowns().addCooldown(this, DwurdySharksConfig.SPETUM_COOLDOWN_TICKS.get());
   }

   private static void dash(ServerPlayer player, int riptide) {
      Vec3 push = player.getLookAngle().scale(3.0 * (1 + riptide) / 4.0);
      player.push(push.x, push.y, push.z);
      player.startAutoSpinAttack(SPIN_TICKS);
      if (player.onGround()) {
         player.move(MoverType.SELF, new Vec3(0.0, 1.2, 0.0));
      }
      SoundEvent sound = riptide >= 3 ? SoundEvents.TRIDENT_RIPTIDE_3 : riptide == 2 ? SoundEvents.TRIDENT_RIPTIDE_2 : SoundEvents.TRIDENT_RIPTIDE_1;
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
   }

   private static void lunge(ServerPlayer player, ItemStack spetum) {
      ServerLevel level = player.serverLevel();
      Vec3 look = player.getLookAngle();
      player.push(look.x * LUNGE_SPEED, 0.1, look.z * LUNGE_SPEED);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
      level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + look.x, player.getY(0.5), player.getZ() + look.z, 1, 0.0, 0.0, 0.0, 0.0);
      int sweeping = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SWEEPING_EDGE, spetum);
      int fireAspect = EnchantmentHelper.getFireAspect(player);
      double range = 1.5 + 0.5 * sweeping;
      Vec3 centre = player.position().add(look.scale(1.5));
      DamageSource source = level.damageSources().playerAttack(player);
      float damage = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE) * LUNGE_DAMAGE_FACTOR;
      for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(range, 1.0 + player.getBbHeight() / 2.0, range),
         other -> isEnemy(player, other))) {
         if (victim.hurt(source, damage + EnchantmentHelper.getDamageBonus(spetum, victim.getMobType()))) {
            victim.knockback(0.4, Mth.sin(player.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(player.getYRot() * Mth.DEG_TO_RAD));
            if (fireAspect > 0) {
               victim.setSecondsOnFire(4 * fireAspect);
            }
            EnchantmentHelper.doPostHurtEffects(victim, player);
            EnchantmentHelper.doPostDamageEffects(player, victim);
            Wounds.stabWithSpetum(victim, player);
         }
      }
      player.resetAttackStrengthTicker();
   }

   /** A sweep must not cost anyone their pets, their armour stands or their friends. */
   private static boolean isEnemy(Player player, LivingEntity other) {
      return other != player && other.isAlive() && !(other instanceof ArmorStand) && !other.isAlliedTo(player) && !player.isPassengerOfSameVehicle(other)
         && !(other instanceof OwnableEntity pet && player.getUUID().equals(pet.getOwnerUUID()))
         && !(other instanceof Player rival && !player.canHarmPlayer(rival)) && player.hasLineOfSight(other);
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.SPEAR;
   }

   /** It takes what a sword takes, and the two enchantments of the trident that mean something to it. */
   @Override
   public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
      return enchantment == Enchantments.RIPTIDE || enchantment == Enchantments.IMPALING || enchantment.category == EnchantmentCategory.WEAPON
         || super.canApplyAtEnchantingTable(stack, enchantment);
   }

   @Override
   public int getEnchantmentValue() {
      return 15;
   }

   @Override
   public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
      return false;
   }

   @Override
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(TranslucentItemRenderer.provider(() -> "spetum", () -> "item/spetum"));
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>(this, "idleController", 0, state -> state.setAndContinue(IDLE)));
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
