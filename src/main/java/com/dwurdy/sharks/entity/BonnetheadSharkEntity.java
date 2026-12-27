package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPlayersGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Bolt;
import com.dwurdy.sharks.entity.behavior.Dryout;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.EntityGriefing;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.item.SharkBucketItem;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.AnimationTest;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** The bonnethead, the only shark that eats plants. It grazes on seagrass. */
public class BonnetheadSharkEntity extends BreedingAnimal {
   private static final RawAnimation SPRINT_ON_LAND = Animations.loop("sprint2");
   private static final BucketSlots BUCKET_SLOTS = new BucketSlots(
      SynchedEntityData.defineId(BonnetheadSharkEntity.class, EntityDataSerializers.INT),
      SynchedEntityData.defineId(BonnetheadSharkEntity.class, EntityDataSerializers.STRING),
      SynchedEntityData.defineId(BonnetheadSharkEntity.class, EntityDataSerializers.INT),
      SynchedEntityData.defineId(BonnetheadSharkEntity.class, EntityDataSerializers.STRING));

   public BonnetheadSharkEntity(EntityType<BonnetheadSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.temptedSwimmer(1.25, 8.0, 3.0, 16.0);
   }

   @Override
   public String defaultTexture() {
      return "bonnet";
   }

   @Override
   protected float bodyScale() {
      return 0.8F;
   }

   @Override
   protected double riderHeight() {
      return 0.5;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(3, new FollowParentGoal(this, 1.0));
      this.goalSelector.addGoal(4, new BiteGoal(this, 15.0));
      this.goalSelector.addGoal(5, new PanicGoal(this, 1.0));
      this.targetSelector.addGoal(8, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.BONNETHEAD_SHARK_PREY));
      this.targetSelector.addGoal(12, new HuntPlayersGoal(this));
      this.goalSelector.addGoal(12, new LeapAtTargetGoal(this, 0.5F));
      this.goalSelector.addGoal(13, new TemptGoal(this, 1.0, Ingredient.of(Items.SEAGRASS), false));
      this.goalSelector.addGoal(14, new RemoveBlockGoal(Blocks.TALL_SEAGRASS, this, 1.0, 32));
      OceanGoals.watch(this, 16, 8.0F, BlacktipReefSharkEntity.class);
      OceanGoals.watch(this, 17, 32.0F, WaterAnimal.class);
      OceanGoals.flee(this, 18, 16.0F, 16.0, 16.0, MegalodonEntity.class);
      OceanGoals.flee(this, 19, 32.0F, 16.0, 16.0, ElderGuardian.class, Guardian.class);
      OceanGoals.flee(this, 21, 16.0F, 16.0, 16.0,
         ShrakEntity.class, TigerSharkEntity.class, MakoSharkEntity.class, BlueSharkEntity.class, BullSharkEntity.class);
      OceanGoals.flee(this, 26, 4.0F, 16.0, 16.0, LemonSharkEntity.class);
      OceanGoals.flee(this, 27, 16.0F, 16.0, 16.0, AxodileEntity.class, Dolphin.class, RemoraEntity.class);
      OceanGoals.flee(this, 30, 16.0F, 1.0, 1.0, WaterAnimal.class);
      OceanGoals.roam(this, 31);
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
      this.graze();
      EatDroppedFood.tick(this);
      BoatRamming.tick(this);
   }

   /** Bites the top off tall seagrass, which leaves short seagrass on the sea floor. */
   private void graze() {
      Level level = this.level();
      BlockPos here = this.blockPosition();
      if (!level.getBlockState(here).is(Blocks.TALL_SEAGRASS) || !EntityGriefing.isAllowed(this)) {
         return;
      }
      BlockPos below = here.below();
      if (level.getBlockState(below).is(Blocks.TALL_SEAGRASS) && level.getBlockState(below.below()).canOcclude()) {
         level.destroyBlock(here, false);
         level.setBlock(below, Blocks.SEAGRASS.defaultBlockState(), Block.UPDATE_ALL);
      } else if (level.getBlockState(below).canOcclude()) {
         level.destroyBlock(here, false);
         level.setBlock(here, Blocks.SEAGRASS.defaultBlockState(), Block.UPDATE_ALL);
      }
   }

   @Override
   protected void reactToHit() {
      Bolt.start(this, "sprint2", 0);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkBucketItem.pickUp(this, player, DwurdySharksModItems.BONNETHEAD_SHARK_BUCKET.get());
      return true;
   }

   @Override
   public boolean isFood(ItemStack stack) {
      return stack.is(Items.SEAGRASS);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      BUCKET_SLOTS.define(builder, 8);
   }

   @Override
   public void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      BUCKET_SLOTS.save(this.entityData, tag);
   }

   @Override
   public void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      BUCKET_SLOTS.load(this.entityData, tag);
   }

   @Override
   public RawAnimation movementAnimation(AnimationTest<?> state) {
      return Animations.swimOrLieOnLand(this, Animations.WALK, SPRINT_ON_LAND);
   }

   @Override
   public int animationBlendTicks() {
      return 2;
   }
}
