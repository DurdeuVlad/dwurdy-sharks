package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPlayersGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Dryout;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.item.SharkBucketItem;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.AnimationTest;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** The cookiecutter shark, a tiny pest that bites round pieces out of everything bigger than itself. */
public class CookiecutterSharkEntity extends SwimmingAnimal {
   private static final BucketSlots BUCKET_SLOTS = new BucketSlots(
      SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.INT),
      SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.STRING),
      SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.INT),
      SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.STRING));

   public CookiecutterSharkEntity(EntityType<CookiecutterSharkEntity> type, Level level) {
      super(type, level, 2);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.05, 4.0, 1.0, 24.0);
   }

   @Override
   public String defaultTexture() {
      return "cookie";
   }

   @Override
   protected float bodyScale() {
      return 1.5F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new PanicGoal(this, 1.2));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(3, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.COOKIECUTTER_SHARK_PREY));
      this.targetSelector.addGoal(25, new HuntPlayersGoal(this));
      this.goalSelector.addGoal(25, new BiteGoal(this, 1.2));
      OceanGoals.roam(this, 27);
      OceanGoals.flee(this, 28, 32.0F, 1.0, 1.2, WaterAnimal.class);
      OceanGoals.watch(this, 30, 6.0F,
         MegalodonEntity.class, BaskingSharkEntity.class, ShrakEntity.class, TigerSharkEntity.class, MakoSharkEntity.class,
         BlueSharkEntity.class, NurseSharkEntity.class, Turtle.class, Dolphin.class);
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
      BoatRamming.tick(this);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkBucketItem.pickUp(this, player, DwurdySharksModItems.COOKIECUTTER_SHARK_BUCKET.get());
      return true;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      BUCKET_SLOTS.define(builder, 4);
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
      return this.isInWater() ? Animations.IDLE : Animations.latchedOrOnLand(this, state, Animations.LAND);
   }

   @Override
   public boolean hasBiteAnimation() {
      return false;
   }
}
