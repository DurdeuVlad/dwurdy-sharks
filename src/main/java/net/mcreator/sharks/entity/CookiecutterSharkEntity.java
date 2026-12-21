package net.mcreator.sharks.entity;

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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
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
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.fluids.FluidType;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.util.GeckoLibUtil;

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
      this.setMaxUpStep(0.6F);
      this.xpReward = 2;
      this.setNoAi(false);
      this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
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

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "cookie");
      this.entityData.define(DATA_health, 4);
      this.entityData.define(DATA_nametag, "");
      this.entityData.define(DATA_oxygen, 0);
      this.entityData.define(DATA_uuid, "");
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
         e -> e.getType().is(DwurdySharksEntityTypeTags.COOKIECUTTER_SHARK_PREY)));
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
               protected double getAttackReachSqr(LivingEntity entity) {
                  return this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth();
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
      return (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("entity.tropical_fish.ambient"));
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("entity.tropical_fish.hurt"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("entity.tropical_fish.death"));
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
      SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
      CookiecutterSharkOnInitialEntitySpawnProcedure.execute(world, this.getX(), this.getY(), this.getZ(), this);
      return retval;
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putInt("Datahealth", (Integer)this.entityData.get(DATA_health));
      compound.putString("Datanametag", (String)this.entityData.get(DATA_nametag));
      compound.putInt("Dataoxygen", (Integer)this.entityData.get(DATA_oxygen));
      compound.putString("Datauuid", (String)this.entityData.get(DATA_uuid));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("Datahealth")) {
         this.entityData.set(DATA_health, compound.getInt("Datahealth"));
      }

      if (compound.contains("Datanametag")) {
         this.entityData.set(DATA_nametag, compound.getString("Datanametag"));
      }

      if (compound.contains("Dataoxygen")) {
         this.entityData.set(DATA_oxygen, compound.getInt("Dataoxygen"));
      }

      if (compound.contains("Datauuid")) {
         this.entityData.set(DATA_uuid, compound.getString("Datauuid"));
      }
   }

   public InteractionResult mobInteract(Player sourceentity, InteractionHand hand) {
      ItemStack itemstack = sourceentity.getItemInHand(hand);
      InteractionResult retval = InteractionResult.sidedSuccess(this.level().isClientSide());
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

   public EntityDimensions getDimensions(Pose pose) {
      return super.getDimensions(pose).scale(1.5F);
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

   @Override
   public MobType getMobType() {
      // 1.21.1 marks this mob through the minecraft:aquatic entity tag; 1.20.1 uses MobType (Impaling, Bane-style checks).
      return MobType.WATER;
   }

   public static void init(SpawnPlacementRegisterEvent event) {
      event.register(
         (EntityType)DwurdySharksModEntities.COOKIECUTTER_SHARK.get(),
         SpawnPlacements.Type.IN_WATER,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (entityType, world, reason, pos, random) -> world.getFluidState(pos.below()).is(FluidTags.WATER)
            && world.getBlockState(pos.above()).is(Blocks.WATER)
            && pos.getY() >= world.getSeaLevel() - 13
            && pos.getY() <= world.getSeaLevel()
            && (!DwurdySharksConfig.OCEAN_ONLY.get() || world.getBiome(pos).is(DwurdySharksBiomeTags.SHARK_SPAWNING_OCEANS)),
         SpawnPlacementRegisterEvent.Operation.REPLACE
      );
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 1.05);
      builder = builder.add(Attributes.MAX_HEALTH, 4.0);
      builder = builder.add(Attributes.ARMOR, 0.0);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 1.0);
      builder = builder.add(Attributes.FOLLOW_RANGE, 24.0);
      return builder.add(ForgeMod.SWIM_SPEED.get(), 1.05);
   }

   private PlayState movementPredicate(AnimationState event) {
      if (this.animationprocedure.equals("empty")) {
         if (this.isInWaterOrBubble()) {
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

   private PlayState procedurePredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty") && event.getController().getAnimationState() == State.STOPPED
         || !this.animationprocedure.equals(this.prevAnim) && !this.animationprocedure.equals("empty")) {
         if (!this.animationprocedure.equals(this.prevAnim)) {
            event.getController().forceAnimationReset();
         }

         event.getController().setAnimation(RawAnimation.begin().thenPlay(this.animationprocedure));
         if (event.getController().getAnimationState() == State.STOPPED) {
            this.animationprocedure = "empty";
            event.getController().forceAnimationReset();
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
      data.add(new AnimationController(this, "movement", 4, this::movementPredicate));
      data.add(new AnimationController(this, "procedure", 4, this::procedurePredicate));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
