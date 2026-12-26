package net.mcreator.sharks.entity;

import javax.annotation.Nullable;
import net.mcreator.sharks.entity.ai.BiteGoal;
import net.mcreator.sharks.entity.ai.HuntPlayersGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.entity.ai.SwimControl;
import net.mcreator.sharks.entity.behavior.BoatRamming;
import net.mcreator.sharks.entity.behavior.Bolt;
import net.mcreator.sharks.entity.behavior.Dryout;
import net.mcreator.sharks.entity.behavior.EatDroppedFood;
import net.mcreator.sharks.entity.behavior.GuardianAlarm;
import net.mcreator.sharks.entity.behavior.Nearby;
import net.mcreator.sharks.entity.behavior.SharkFeeding;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.GlowSquid;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The nurse shark, the only shark of the sea that can be tamed. It keeps its owner company in the water. */
public class NurseSharkEntity extends TameableShark {
   private static final double SPEED_BESIDE_OWNER = 1.25;

   public NurseSharkEntity(EntityType<NurseSharkEntity> type, Level level) {
      super(type, level, 3);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.moveControl = new SwimControl(this);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.9, 20.0, 6.0, 32.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.25);
   }

   @Override
   public String defaultTexture() {
      return "nurse";
   }

   @Override
   protected float bodyScale() {
      return 1.05F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.FISH_BUCKET.get()), false));
      this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this) {
         @Override
         public boolean canUse() {
            return super.canUse() && NurseSharkEntity.this.isTargetFairGame();
         }

         @Override
         public boolean canContinueToUse() {
            return super.canContinueToUse() && NurseSharkEntity.this.isTargetFairGame();
         }
      });
      this.goalSelector.addGoal(3, new DefendOwnerGoal());
      this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(5, new FollowParentGoal(this, 0.8));
      this.goalSelector.addGoal(6, new BiteGoal(this, 1.2));
      this.targetSelector.addGoal(7, new HurtByTargetGoal(this));
      OceanGoals.roam(this, 8);
      this.targetSelector.addGoal(9, new HuntWildGoal<>(CookiecutterSharkEntity.class));
      this.targetSelector.addGoal(10, new HuntWildGoal<>(Squid.class));
      this.targetSelector.addGoal(11, new HuntWildGoal<>(GlowSquid.class));
      this.targetSelector.addGoal(12, new HuntPlayersGoal(this, player -> !this.isOwnedBy(player)));
      this.goalSelector.addGoal(12, new PanicGoal(this, 1.2));
      this.goalSelector.addGoal(13, new RandomLookAroundGoal(this));
      OceanGoals.watch(this, 15, 16.0F, WaterAnimal.class);
      OceanGoals.flee(this, 16, 32.0F, 1.0, 1.2, MegalodonEntity.class);
      OceanGoals.flee(this, 17, 16.0F, 1.0, 1.2,
         Dolphin.class, ShrakEntity.class, TigerSharkEntity.class, MakoSharkEntity.class, RemoraEntity.class, Drowned.class,
         AxodileEntity.class);
   }

   private void behave() {
      Dryout.tick(this);
      if (Nearby.isTurnOf(this, 10)) {
         this.followOwner();
      }
      if (Nearby.isTurnOf(this, 100)) {
         this.keepUpWithOwner();
      }
      EatDroppedFood.tick(this);
      BoatRamming.tick(this);
      BoatRamming.leaveBoat(this);
   }

   /** Swims to the owner while the owner is in or on the water and any player is near. */
   public void followOwner() {
      if (!(this.getOwner() instanceof Player owner) || this.level().getEntitiesOfClass(Player.class, Nearby.cube(this, 64.0)).isEmpty()) {
         return;
      }
      BlockPos feet = owner.blockPosition();
      if (!this.level().getFluidState(feet).is(FluidTags.WATER) && !this.level().getFluidState(feet.below()).is(FluidTags.WATER)) {
         return;
      }
      this.getNavigation().moveTo(owner.getX(), owner.getY(), owner.getZ(), 1.0);
      if (this.isInWaterOrBubble()) {
         this.getAttribute(NeoForgeMod.SWIM_SPEED).setBaseValue(SPEED_BESIDE_OWNER);
      }
   }

   private void keepUpWithOwner() {
      if (this.getOwner() instanceof Player && this.isInWaterOrBubble()) {
         this.setAnimation("sprint");
         this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1, true, false));
         this.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 600, 1, true, false));
      }
   }

   @Override
   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide()) {
         this.behave();
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide()) {
         Bolt.start(this, "sprint", 1);
      }
      return super.hurt(source, amount);
   }

   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      InteractionResult result = super.mobInteract(player, hand);
      SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), DwurdySharksConfig.NURSE_SHARK_COOLDOWN_SECONDS, null, () -> {
         if (DwurdySharksConfig.FEEDING_BONUS_DURATION_PERCENT.get() > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.HEAL, 5, 1, false, false));
         }
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, true, false));
      }, SoundEvents.FOX_BITE);
      return result;
   }

   /** Its owner recovers beside it. */
   @Override
   public void playerTouch(Player player) {
      super.playerTouch(player);
      if (!this.level().isClientSide() && this.isOwnedBy(player)) {
         player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, true));
      }
   }

   @Override
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData group) {
      SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group);
      GuardianAlarm.raise(level, this);
      return result;
   }

   @Override
   protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
      return super.getPassengerAttachmentPoint(passenger, dimensions, scale).add(0.0, 0.5, 0.0);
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

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrIdle(this, state, Animations.WALK);
   }

   @Override
   public int animationBlendTicks() {
      return 2;
   }
}
