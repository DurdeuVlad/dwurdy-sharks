package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.AmphibiousControl;
import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.BreachGoal;
import com.dwurdy.sharks.entity.ai.DazedGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.ai.RollGoal;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.EntityGriefing;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * The armoured greater axodile. On the ground it rolls itself up and charges, which leaves it dazed when it runs into
 * something. In the water it leaps at victims above it, through the ice if need be.
 */
public class GreaterAxodileEntity extends SwimmingAnimal {
   private static final EntityDataAccessor<Boolean> ROLLING = SynchedEntityData.defineId(GreaterAxodileEntity.class, EntityDataSerializers.BOOLEAN);
   private static final RawAnimation ROLL = Animations.loop("roll");
   private static final RawAnimation IDLE_ON_LAND = Animations.loop("idle_land");
   private static final RawAnimation LEAP = RawAnimation.begin().thenPlay("waterjump");
   private static final RawAnimation FALL = Animations.loop("fall");
   private static final RawAnimation SWIM_UP = Animations.loop("swimup");
   private static final float SPEED_ON_LAND = 0.25F;
   private static final double FALLS_HARD = 0.2;
   private static final int DAZED_TICKS = 60;
   private static final int ICE_BREAKING_RADIUS = 2;
   private int dazedTicks;
   private double fallSpeed;

   public GreaterAxodileEntity(EntityType<GreaterAxodileEntity> type, Level level) {
      super(type, level, 10);
      this.moveControl = new AmphibiousControl(this, SPEED_ON_LAND);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.0, 40.0, 18.0, 16.0).add(Attributes.KNOCKBACK_RESISTANCE, 5.0)
         .add(Attributes.ARMOR, 40.0).add(Attributes.STEP_HEIGHT, 1.6);
   }

   @Override
   public String defaultTexture() {
      return "greateraxodile";
   }

   @Override
   protected float bodyScale() {
      return 3.0F;
   }

   @Override
   protected void registerGoals() {
      BreachGoal breach = new BreachGoal(this);
      this.goalSelector.addGoal(0, new DazedGoal(this));
      this.goalSelector.addGoal(1, breach);
      this.goalSelector.addGoal(2, new RollGoal(this, breach));
      this.goalSelector.addGoal(3, new BiteGoal(this, 1.5, 18.0625));
      this.targetSelector.addGoal(4, new HurtByTargetGoal(this));
      OceanGoals.roam(this, 5);
      this.goalSelector.addGoal(6, new RandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
      OceanGoals.watch(this, 8, 16.0F, Turtle.class);
      OceanGoals.flee(this, 9, 32.0F, 1.0, 1.2, MegalodonEntity.class);
      this.targetSelector.addGoal(10, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.GREATER_AXODILE_PREY));
   }

   @Override
   protected PathNavigation createNavigation(Level level) {
      return new AmphibiousPathNavigation(this, level);
   }

   @Override
   protected void behave() {
      if (this.dazedTicks > 0) {
         this.dazedTicks--;
      }
      if (this.getVehicle() instanceof RollParticleEntity) {
         // Up to 1.6.2 it rolled by riding an invisible helper. One that was saved in the middle of that is still on it.
         this.stopRiding();
      }
      this.landHeavily();
      this.breakIceAbove();
      EatDroppedFood.tick(this);
      BoatRamming.tick(this);
   }

   private void landHeavily() {
      if (this.onGround() && !this.isInWaterOrBubble()) {
         if (this.fallSpeed > FALLS_HARD) {
            this.playSound(DwurdySharksModSounds.LANDING_IMPACT.get(), 2.0F, 1.0F);
         }
         this.fallSpeed = 0.0;
      } else {
         this.fallSpeed = -this.getDeltaMovement().y;
      }
   }

   private void breakIceAbove() {
      if (!EntityGriefing.isAllowed(this)) {
         return;
      }
      for (double height = 0.5; height <= 2.0; height += 0.5) {
         this.breakIce(BlockPos.containing(this.getX(), this.getY() + height, this.getZ()));
      }
   }

   /** Clears a square of ice, for a leap or a roll. */
   public void breakIceAround(BlockPos centre) {
      if (EntityGriefing.isAllowed(this)) {
         BlockPos.betweenClosed(centre.offset(-ICE_BREAKING_RADIUS, 0, -ICE_BREAKING_RADIUS), centre.offset(ICE_BREAKING_RADIUS, 0, ICE_BREAKING_RADIUS))
            .forEach(this::breakIce);
      }
   }

   private void breakIce(BlockPos pos) {
      if (this.level().getBlockState(pos).is(BlockTags.ICE)) {
         this.level().destroyBlock(pos, false, this);
      }
   }

   public boolean isRolling() {
      return this.entityData.get(ROLLING);
   }

   public void setRolling(boolean rolling) {
      this.entityData.set(ROLLING, rolling);
   }

   /** It ran into something and has to come to its senses. */
   public void daze() {
      this.dazedTicks = DAZED_TICKS;
      this.setDeltaMovement(this.getDeltaMovement().scale(-0.5));
      this.playSound(SoundEvents.WITHER_BREAK_BLOCK, 1.0F, 1.0F);
   }

   public boolean isDazed() {
      return this.dazedTicks > 0;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ROLLING, false);
   }

   /** Rolled up, nothing that flies gets through the shell. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.isRolling() || !source.is(DamageTypeTags.IS_PROJECTILE)) {
         return super.hurt(source, amount);
      }
      if (this.level() instanceof ServerLevel level) {
         this.playSound(SoundEvents.ARMOR_STAND_BREAK, 1.0F, 0.5F);
         level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + 1.0, this.getZ(), 5, 0.2, 0.2, 0.2, 0.05);
      }
      return false;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.TURTLE_AMBIENT_LAND;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.SHULKER_HURT_CLOSED;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SHULKER_DEATH;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      double rising = this.getDeltaMovement().y;
      if (this.isRolling()) {
         return ROLL;
      } else if (this.isInWaterOrBubble()) {
         return rising > 0.1 ? SWIM_UP : Animations.SWIM;
      } else if (!this.onGround() && Math.abs(rising) > FALLS_HARD) {
         return rising > 0.0 ? LEAP : FALL;
      }
      return Animations.isMoving(state) ? Animations.WALK : IDLE_ON_LAND;
   }
}
