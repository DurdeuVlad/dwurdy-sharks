package net.mcreator.sharks.entity;

import net.mcreator.sharks.utils.SharkAnimations;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import javax.annotation.Nullable;
import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksBiomeTags;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.procedures.SharkAttackBoatProcedure;
import net.mcreator.sharks.procedures.StopRidingBoatProcedure;
import net.mcreator.sharks.procedures.AggressiveSharksProcedureProcedure;
import net.mcreator.sharks.procedures.CookiecutterSharkOnEntityTickUpdateProcedure;
import net.mcreator.sharks.procedures.CookiecutterSharkOnInitialEntitySpawnProcedure;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.item.SharkBucketItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.fluids.FluidType;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;

public class CookiecutterSharkEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_health = SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<String> DATA_nametag = SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_oxygen = SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<String> DATA_uuid = SynchedEntityData.defineId(CookiecutterSharkEntity.class, EntityDataSerializers.STRING);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public CookiecutterSharkEntity(EntityType<CookiecutterSharkEntity> type, Level world) {
      super(type, world);
      this.xpReward = 2;
      this.setNoAi(false);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.moveControl = new MoveControl(this) {
         public void tick() {
            if (CookiecutterSharkEntity.this.isInWater()) {
               CookiecutterSharkEntity.this.setDeltaMovement(CookiecutterSharkEntity.this.getDeltaMovement().add(0.0, 0.005, 0.0));
            }

            if (this.operation == Operation.MOVE_TO && !CookiecutterSharkEntity.this.getNavigation().isDone()) {
               double dx = this.wantedX - CookiecutterSharkEntity.this.getX();
               double dy = this.wantedY - CookiecutterSharkEntity.this.getY();
               double dz = this.wantedZ - CookiecutterSharkEntity.this.getZ();
               float f = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
               float f1 = (float)(this.speedModifier * CookiecutterSharkEntity.this.getAttribute(Attributes.MOVEMENT_SPEED).getValue());
               CookiecutterSharkEntity.this.setYRot(this.rotlerp(CookiecutterSharkEntity.this.getYRot(), f, 10.0F));
               CookiecutterSharkEntity.this.yBodyRot = CookiecutterSharkEntity.this.getYRot();
               CookiecutterSharkEntity.this.yHeadRot = CookiecutterSharkEntity.this.getYRot();
               if (CookiecutterSharkEntity.this.isInWater()) {
                  CookiecutterSharkEntity.this.setSpeed((float)CookiecutterSharkEntity.this.getAttribute(Attributes.MOVEMENT_SPEED).getValue());
                  float f2 = -((float)(Mth.atan2(dy, (float)Math.sqrt(dx * dx + dz * dz)) * (180.0 / Math.PI)));
                  f2 = Mth.clamp(Mth.wrapDegrees(f2), -85.0F, 85.0F);
                  CookiecutterSharkEntity.this.setXRot(this.rotlerp(CookiecutterSharkEntity.this.getXRot(), f2, 5.0F));
                  float f3 = Mth.cos(CookiecutterSharkEntity.this.getXRot() * (float) (Math.PI / 180.0));
                  CookiecutterSharkEntity.this.setZza(f3 * f1);
                  CookiecutterSharkEntity.this.setYya((float)(f1 * dy));
               } else {
                  CookiecutterSharkEntity.this.setSpeed(f1 * 0.05F);
               }
            } else {
               CookiecutterSharkEntity.this.setSpeed(0.0F);
               CookiecutterSharkEntity.this.setYya(0.0F);
               CookiecutterSharkEntity.this.setZza(0.0F);
            }
         }
      };
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SHOOT, false);
      builder.define(ANIMATION, "undefined");
      builder.define(TEXTURE, "cookie");
      builder.define(DATA_health, 4);
      builder.define(DATA_nametag, "");
      builder.define(DATA_oxygen, 0);
      builder.define(DATA_uuid, "");
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   protected PathNavigation createNavigation(Level world) {
      return new WaterBoundPathNavigation(this, world);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new PanicGoal(this, 1.2));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, true,
         (e, level) -> e.is(DwurdySharksEntityTypeTags.COOKIECUTTER_SHARK_PREY)));
      this.targetSelector.addGoal(25, new NearestAttackableTargetGoal(this, Player.class, true, true) {
         public boolean canUse() {
            return super.canUse() && AggressiveSharksProcedureProcedure.execute(CookiecutterSharkEntity.this.level());
         }

         public boolean canContinueToUse() {
            return super.canContinueToUse() && AggressiveSharksProcedureProcedure.execute(CookiecutterSharkEntity.this.level());
         }
      });
      this.goalSelector
         .addGoal(
            25,
            new MeleeAttackGoal(this, 1.2, false) {
               protected boolean canPerformAttack(LivingEntity entity) {
                  return this.isTimeToAttack()
                     && this.mob.distanceToSqr(entity) < this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth()
                     && this.mob.getSensing().hasLineOfSight(entity);
               }
            }
         );
      this.goalSelector.addGoal(27, new RandomSwimmingGoal(this, 1.0, 40));
      this.goalSelector.addGoal(28, new AvoidEntityGoal(this, WaterAnimal.class, 32.0F, 1.0, 1.2));
      this.goalSelector.addGoal(30, new LookAtPlayerGoal(this, MegalodonEntity.class, 6.0F));
      this.goalSelector.addGoal(31, new LookAtPlayerGoal(this, BaskingSharkEntity.class, 6.0F));
      this.goalSelector.addGoal(32, new LookAtPlayerGoal(this, ShrakEntity.class, 6.0F));
      this.goalSelector.addGoal(33, new LookAtPlayerGoal(this, TigerSharkEntity.class, 6.0F));
      this.goalSelector.addGoal(34, new LookAtPlayerGoal(this, MakoSharkEntity.class, 6.0F));
      this.goalSelector.addGoal(35, new LookAtPlayerGoal(this, BlueSharkEntity.class, 6.0F));
      this.goalSelector.addGoal(36, new LookAtPlayerGoal(this, NurseSharkEntity.class, 6.0F));
      this.goalSelector.addGoal(37, new LookAtPlayerGoal(this, Turtle.class, 6.0F));
      this.goalSelector.addGoal(38, new LookAtPlayerGoal(this, Dolphin.class, 6.0F));
   }

   public SoundEvent getAmbientSound() {
      return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.tropical_fish.ambient"));
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.tropical_fish.hurt"));
   }

   public SoundEvent getDeathSound() {
      return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.tropical_fish.death"));
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData livingdata) {
      SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata);
      CookiecutterSharkOnInitialEntitySpawnProcedure.execute(world, this.getX(), this.getY(), this.getZ(), this);
      return retval;
   }

   public void addAdditionalSaveData(ValueOutput compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putInt("Datahealth", (Integer)this.entityData.get(DATA_health));
      compound.putString("Datanametag", (String)this.entityData.get(DATA_nametag));
      compound.putInt("Dataoxygen", (Integer)this.entityData.get(DATA_oxygen));
      compound.putString("Datauuid", (String)this.entityData.get(DATA_uuid));
   }

   public void readAdditionalSaveData(ValueInput compound) {
      super.readAdditionalSaveData(compound);
      compound.getString("Texture").ifPresent(this::setTexture);

      this.entityData.set(DATA_health, compound.getIntOr("Datahealth", this.entityData.get(DATA_health)));

      compound.getString("Datanametag").ifPresent(value -> this.entityData.set(DATA_nametag, value));

      this.entityData.set(DATA_oxygen, compound.getIntOr("Dataoxygen", this.entityData.get(DATA_oxygen)));

      compound.getString("Datauuid").ifPresent(value -> this.entityData.set(DATA_uuid, value));
   }

   public InteractionResult mobInteract(Player sourceentity, InteractionHand hand) {
      ItemStack itemstack = sourceentity.getItemInHand(hand);
      InteractionResult retval = InteractionResult.SUCCESS;
      super.mobInteract(sourceentity, hand);
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      Level world = this.level();
      SharkBucketItem.pickUp(this, sourceentity, DwurdySharksModItems.COOKIECUTTER_SHARK_BUCKET.get());
      return retval;
   }

   public void baseTick() {
      super.baseTick();
      CookiecutterSharkOnEntityTickUpdateProcedure.execute(this.level(), this);
      SharkAttackBoatProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      StopRidingBoatProcedure.execute(this);
   }

   public EntityDimensions getDefaultDimensions(Pose pose) {
      return super.getDefaultDimensions(pose).scale(1.5F);
   }

   public boolean canDrownInFluidType(FluidType type) {
      return false;
   }

   public boolean checkSpawnObstruction(LevelReader world) {
      return world.isUnobstructed(this);
   }

   public boolean isPushedByFluid() {
      return false;
   }

   public void aiStep() {
      super.aiStep();
      this.updateSwingTime();
   }

   public static void init(RegisterSpawnPlacementsEvent event) {
      event.register(
         (EntityType)DwurdySharksModEntities.COOKIECUTTER_SHARK.get(),
         SpawnPlacementTypes.IN_WATER,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (entityType, world, reason, pos, random) -> world.getFluidState(pos.below()).is(FluidTags.WATER)
            && world.getBlockState(pos.above()).is(Blocks.WATER)
            && pos.getY() >= world.getSeaLevel() - 13
            && pos.getY() <= world.getSeaLevel()
            && (!DwurdySharksConfig.OCEAN_ONLY.get() || world.getBiome(pos).is(DwurdySharksBiomeTags.SHARK_SPAWNING_OCEANS)),
         net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE
      );
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 1.05);
      builder = builder.add(Attributes.MAX_HEALTH, 4.0);
      builder = builder.add(Attributes.ARMOR, 0.0);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 1.0);
      builder = builder.add(Attributes.FOLLOW_RANGE, 24.0);
      builder = builder.add(Attributes.STEP_HEIGHT, 0.6);
      return builder.add(NeoForgeMod.SWIM_SPEED, 1.05);
   }

   private PlayState movementPredicate(AnimationTest<?> event) {
      if (this.animationprocedure.equals("empty")) {
         if (this.isInWater()) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
         } else if (this.isSprinting()) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("swim"));
         } else if (this.isVehicle() && event.isMoving()) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
         } else {
            return this.isAggressive() && event.isMoving() && !this.isVehicle()
               ? event.setAndContinue(RawAnimation.begin().thenLoop("swim"))
               : event.setAndContinue(RawAnimation.begin().thenLoop("flop"));
         }
      } else {
         return PlayState.STOP;
      }
   }

   private PlayState procedurePredicate(AnimationTest<?> event) {
      if (!this.animationprocedure.equals("empty") && SharkAnimations.isStopped(event.controller())
         || !this.animationprocedure.equals(this.prevAnim) && !this.animationprocedure.equals("empty")) {
         if (!this.animationprocedure.equals(this.prevAnim)) {
            event.controller().reset();
         }

         event.controller().setAnimation(RawAnimation.begin().thenPlay(this.animationprocedure));
         if (SharkAnimations.isStopped(event.controller())) {
            this.animationprocedure = "empty";
            event.controller().reset();
         }
      } else if (this.animationprocedure.equals("empty")) {
         this.prevAnim = "empty";
         return PlayState.STOP;
      }

      this.prevAnim = this.animationprocedure;
      return PlayState.CONTINUE;
   }

   public String getSyncedAnimation() {
      return (String)this.entityData.get(ANIMATION);
   }

   public void setAnimation(String animation) {
      // Already idle: resending "empty" every tick would only produce entity data packets.
      if ("empty".equals(animation) && "empty".equals(this.animationprocedure) && "undefined".equals(this.getSyncedAnimation())) {
         return;
      }

      this.entityData.set(ANIMATION, animation);
   }

   public void registerControllers(ControllerRegistrar data) {
      data.add(new AnimationController<>("movement", 4, this::movementPredicate));
      data.add(new AnimationController<>("procedure", 4, this::procedurePredicate));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
