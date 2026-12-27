package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.SwimControl;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Flopping;
import com.dwurdy.sharks.entity.behavior.GuardianAlarm;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

/** A shark that can be tamed and lives in the water: {@link TameableShark} with the ways of a {@link SwimmingAnimal}. */
public abstract class TameableSwimmer extends TameableShark {
   protected TameableSwimmer(EntityType<? extends TameableSwimmer> type, Level level, int experience) {
      super(type, level, experience);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.moveControl = new SwimControl(this);
   }

   /** How far above its usual seat a rider sits. */
   protected double riderHeight() {
      return 0.0;
   }

   /** What the animal does by itself every tick, on the server. */
   protected abstract void behave();

   /** Something hit the animal; it may still turn out that no damage was done. Server only. */
   protected void reactToHit() {
   }

   @Override
   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide()) {
         this.behave();
         Flopping.tick(this);
         BoatRamming.leaveBoat(this);
      }
   }

   @Override
   public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
      if (!this.level().isClientSide()) {
         this.reactToHit();
      }
      return super.hurtServer(level, source, amount);
   }

   @Override
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
      SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group);
      GuardianAlarm.raise(level, this);
      return result;
   }

   @Override
   protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
      return super.getPassengerAttachmentPoint(passenger, dimensions, scale).add(0.0, this.riderHeight(), 0.0);
   }

   @Override
   protected PathNavigation createNavigation(Level level) {
      return new WaterBoundPathNavigation(this, level);
   }

   @Override
   public boolean canDrownInFluidType(FluidType type) {
      return false;
   }

   @Override
   public boolean isPushedByFluid() {
      return false;
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader level) {
      return level.isUnobstructed(this);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.TROPICAL_FISH_AMBIENT;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.TROPICAL_FISH_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.TROPICAL_FISH_DEATH;
   }
}
