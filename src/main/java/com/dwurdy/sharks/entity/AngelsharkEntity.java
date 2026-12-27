package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.AngelsharkDigGoal;
import com.dwurdy.sharks.entity.ai.AngelsharkHideGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.Seabed;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Dryout;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.SharkFeeding;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.AnimationTest;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The angelshark. When it is hungry it lies buried in the sand until prey comes close. A fed one digs up lost things
 * for whoever fed it.
 */
public class AngelsharkEntity extends SwimmingAnimal {
   private static final EntityDataAccessor<Boolean> HIDDEN = SynchedEntityData.defineId(AngelsharkEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DIGGING = SynchedEntityData.defineId(AngelsharkEntity.class, EntityDataSerializers.BOOLEAN);
   private static final RawAnimation HIDE = Animations.loop("hide");
   private static final RawAnimation BURROW = Animations.loop("burrow");
   private static final EntityDimensions BURIED = EntityDimensions.fixed(1.0F, 0.2F);
   private static final int FULL_STOMACH = 5;
   private static final int HUNTS_BELOW = 2;
   private static final int DIGESTION_TICKS = 2400;
   private static final int HEALING_TICKS = 40;
   private static final int AMBUSH_COOLDOWN_TICKS = 100;
   private int stomach;
   private int digestionTicks;
   private int ambushCooldown;

   public AngelsharkEntity(EntityType<AngelsharkEntity> type, Level level) {
      super(type, level, 1);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.8, 20.0, 4.0, 16.0);
   }

   @Override
   public String defaultTexture() {
      return "angelshark";
   }

   @Override
   protected float bodyScale() {
      return 1.0F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(2, new AngelsharkDigGoal(this));
      this.goalSelector.addGoal(3, new AngelsharkHideGoal(this));
      this.goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1.0, 10));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.ANGELSHARK_PREY) {
         @Override
         public boolean canUse() {
            return AngelsharkEntity.this.stomach < HUNTS_BELOW && AngelsharkEntity.this.isReadyToAmbush() && super.canUse();
         }
      });
      this.goalSelector.addGoal(10, new PanicGoal(this, 1.2));
      this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));
   }

   // ---- hunger ----

   public boolean isHungry() {
      return this.stomach == 0;
   }

   public boolean isReadyToAmbush() {
      return this.ambushCooldown <= 0;
   }

   public void restFromAmbush() {
      this.ambushCooldown = AMBUSH_COOLDOWN_TICKS;
   }

   private void fillStomach() {
      this.stomach = FULL_STOMACH;
      this.digestionTicks = 0;
      this.restFromAmbush();
      this.setTarget(null);
   }

   private void digest() {
      if (this.ambushCooldown > 0) {
         this.ambushCooldown--;
      }
      if (this.stomach == 0) {
         return;
      }
      boolean hurt = this.getHealth() < this.getMaxHealth();
      if (++this.digestionTicks % HEALING_TICKS == 0 && hurt) {
         this.heal(1.0F);
         this.stomach--;
      } else if (this.digestionTicks >= DIGESTION_TICKS) {
         this.digestionTicks = 0;
         this.stomach--;
      }
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
      this.digest();
      if (this.stomach < HUNTS_BELOW && !this.isDigging() && !this.isHidden() && EatDroppedFood.tick(this)) {
         this.fillStomach();
      }
      BoatRamming.tick(this);
   }

   @Override
   protected boolean onRightClick(Player player) {
      if (this.level().isClientSide() || this.isDigging() || !player.isHolding(DwurdySharksModItems.FISH_BUCKET.get())) {
         return true;
      }
      if (Seabed.findNear(this) == null) {
         player.sendOverlayMessage(Component.translatable("message.dwurdysharks.nothing_to_dig"));
         return true;
      }
      SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), null, () -> {
         this.fillStomach();
         this.setDigging(true);
      }, SoundEvents.GENERIC_EAT.value());
      return true;
   }

   // ---- hiding and digging ----

   public boolean isHidden() {
      return this.entityData.get(HIDDEN);
   }

   public void setHidden(boolean hidden) {
      this.entityData.set(HIDDEN, hidden);
   }

   public boolean isDigging() {
      return this.entityData.get(DIGGING);
   }

   public void setDigging(boolean digging) {
      this.entityData.set(DIGGING, digging);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(HIDDEN, false);
      builder.define(DIGGING, false);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (HIDDEN.equals(key)) {
         this.refreshDimensions();
      }
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return this.isHidden() ? BURIED : super.getDefaultDimensions(pose);
   }

   @Override
   public boolean isPushable() {
      return !this.isHidden() && super.isPushable();
   }

   @Override
   protected void doPush(Entity other) {
      if (!this.isHidden()) {
         super.doPush(other);
      }
   }

   @Override
   public void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Digging", this.isDigging());
      tag.putInt("AmbushCooldown", this.ambushCooldown);
      tag.putInt("Stomach", this.stomach);
      tag.putInt("DigestionTicks", this.digestionTicks);
   }

   @Override
   public void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      this.setDigging(tag.getBooleanOr("Digging", false));
      this.ambushCooldown = tag.getIntOr("AmbushCooldown", 0);
      this.stomach = Mth.clamp(tag.getIntOr("Stomach", 0), 0, FULL_STOMACH);
      this.digestionTicks = tag.getIntOr("DigestionTicks", 0);
   }

   @Override
   public RawAnimation movementAnimation(AnimationTest<?> state) {
      if (this.isHidden()) {
         return HIDE;
      } else if (this.isDigging() && !Animations.isMoving(state)) {
         return BURROW;
      }
      return this.isInWater() ? Animations.WALK : Animations.LAND;
   }
}
