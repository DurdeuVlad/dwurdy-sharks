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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.fluids.FluidType;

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
      this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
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
         player.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.PREY.get(), 60, 0, true, false));
      }
   }

   // ---- the same for all ----

   @Override
   public AnimalVisuals visuals() {
      return this.visuals;
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      SLOTS.define(this.entityData, this.defaultTexture());
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      this.visuals.save(tag);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.visuals.load(tag);
   }

   @Override
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData group,
      @Nullable CompoundTag tag) {
      SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group, tag);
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
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide()) {
         this.reactToHit();
      }
      return super.hurt(source, amount);
   }

   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      InteractionResult result = super.mobInteract(player, hand);
      return this.onRightClick(player) ? InteractionResult.sidedSuccess(this.level().isClientSide()) : result;
   }

   @Override
   public EntityDimensions getDimensions(Pose pose) {
      return super.getDimensions(pose).scale(this.bodyScale());
   }

   @Override
   public double getPassengersRidingOffset() {
      return super.getPassengersRidingOffset() + this.riderHeight();
   }

   @Override
   protected PathNavigation createNavigation(Level level) {
      return new WaterBoundPathNavigation(this, level);
   }

   /** The game asks for this where later versions have the entity tag aquatic, for example for Impaling. */
   @Override
   public MobType getMobType() {
      return MobType.WATER;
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
