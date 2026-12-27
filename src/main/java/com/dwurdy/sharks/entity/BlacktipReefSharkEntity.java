package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPlayersGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.Bolt;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.item.SharkBucketItem;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.AnimationTest;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** The blacktip reef shark, small enough for a bucket. */
public class BlacktipReefSharkEntity extends BreedingAnimal {
   private static final BucketSlots BUCKET_SLOTS = new BucketSlots(
      SynchedEntityData.defineId(BlacktipReefSharkEntity.class, EntityDataSerializers.INT),
      SynchedEntityData.defineId(BlacktipReefSharkEntity.class, EntityDataSerializers.STRING),
      SynchedEntityData.defineId(BlacktipReefSharkEntity.class, EntityDataSerializers.INT),
      SynchedEntityData.defineId(BlacktipReefSharkEntity.class, EntityDataSerializers.STRING));

   public BlacktipReefSharkEntity(EntityType<BlacktipReefSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.temptedSwimmer(1.35, 10.0, 4.0, 8.0);
   }

   @Override
   public String defaultTexture() {
      return "blacktip";
   }

   @Override
   protected float bodyScale() {
      return 0.875F;
   }

   @Override
   protected double riderHeight() {
      return 0.5;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(2, new FollowParentGoal(this, 1.0));
      this.goalSelector.addGoal(3, new BiteGoal(this, 15.0));
      this.goalSelector.addGoal(4, new PanicGoal(this, 1.0));
      this.targetSelector.addGoal(7, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(8, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.BLACKTIP_REEF_SHARK_PREY));
      this.targetSelector.addGoal(18, new HuntPlayersGoal(this));
      this.goalSelector.addGoal(18, new LeapAtTargetGoal(this, 0.5F));
      this.goalSelector.addGoal(19, new TemptGoal(this, 1.0, Ingredient.of(Items.COD), false));
      OceanGoals.watch(this, 21, 16.0F, BonnetheadSharkEntity.class, WaterAnimal.class);
      OceanGoals.flee(this, 23, 32.0F, 16.0, 16.0, ElderGuardian.class, Guardian.class);
      OceanGoals.flee(this, 25, 16.0F, 16.0, 16.0, ShrakEntity.class, TigerSharkEntity.class, MakoSharkEntity.class, BullSharkEntity.class);
      OceanGoals.flee(this, 29, 8.0F, 16.0, 16.0, BlueSharkEntity.class);
      OceanGoals.flee(this, 30, 16.0F, 16.0, 16.0, AxodileEntity.class, Dolphin.class, RemoraEntity.class);
      OceanGoals.flee(this, 33, 32.0F, 1.0, 1.0, WaterAnimal.class);
      OceanGoals.roam(this, 34);
   }

   @Override
   protected void reactToHit() {
      Bolt.start(this, "sprint2", 0);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkBucketItem.pickUp(this, player, DwurdySharksModItems.BLACKTIP_REEF_SHARK_BUCKET.get());
      return true;
   }

   @Override
   public boolean isFood(ItemStack stack) {
      return stack.is(Items.COD);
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
      return Animations.swimOrLieOnLand(this, Animations.WALK, Animations.SPRINT);
   }

   @Override
   public int animationBlendTicks() {
      return 2;
   }
}
