package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.SwimControl;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Despawn;
import com.dwurdy.sharks.entity.behavior.Dryout;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.Flopping;
import com.dwurdy.sharks.entity.behavior.GuardianAlarm;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import javax.annotation.Nullable;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

/** An animal of the open sea that neither breeds nor can be tamed: most sharks, and the small fish around them. */
public abstract class SwimmingAnimal extends PathfinderMob implements OceanAnimal {
   private static final AnimalVisuals.Slots SLOTS = new AnimalVisuals.Slots(
      SynchedEntityData.defineId(SwimmingAnimal.class, EntityDataSerializers.BOOLEAN),
      SynchedEntityData.defineId(SwimmingAnimal.class, EntityDataSerializers.STRING),
      SynchedEntityData.defineId(SwimmingAnimal.class, EntityDataSerializers.STRING));

   private final AnimalVisuals visuals = new AnimalVisuals(this, SLOTS);

   protected SwimmingAnimal(EntityType<? extends SwimmingAnimal> type, Level level, int experience) {
      super(type, level);
      this.xpReward = experience;
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.moveControl = new SwimControl(this);
   }

   // ---- what a species decides ----

   /** How much bigger the animal is than the size its entity type was registered with. */
   protected abstract float bodyScale();

   /** How far above its usual seat a rider sits. */
   protected double riderHeight() {
      return 0.0;
   }

   /** What the animal does by itself every tick, on the server. */
   protected void behave() {
      Dryout.tick(this);
      EatDroppedFood.tick(this);
      BoatRamming.tick(this);
   }

   /** Something hit the animal; it may still turn out that no damage was done. Server only. */
   protected void reactToHit() {
   }

   /** A player used a hand on the animal. Returns true if the species reacts to that at all. */
   protected boolean onRightClick(Player player) {
      return false;
   }

   /** The player who touched this shark smells of prey for a while. */
   protected static void markAsPrey(Player player) {
      if (!player.level().isClientSide()) {
         player.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.PREY, 60, 0, true, false));
      }
   }

   // ---- the same for all ----

   @Override
   public AnimalVisuals visuals() {
      return this.visuals;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      SLOTS.define(builder, this.defaultTexture());
   }

   @Override
   public void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      this.visuals.save(tag);
   }

   @Override
   public void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      this.visuals.load(tag);
   }

   @Override
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
      SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group);
      GuardianAlarm.raise(level, this);
      return result;
   }

   @Override
   public void tick() {
      Despawn.tick(this);
      this.visuals.tick();
      super.tick();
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
   public void aiStep() {
      super.aiStep();
      this.updateSwingTime();
   }

   @Override
   public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
      if (!this.level().isClientSide()) {
         this.reactToHit();
      }
      return super.hurtServer(level, source, amount);
   }

   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      InteractionResult result = super.mobInteract(player, hand);
      return this.onRightClick(player) ? InteractionResult.SUCCESS : result;
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return super.getDefaultDimensions(pose).scale(this.bodyScale());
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
