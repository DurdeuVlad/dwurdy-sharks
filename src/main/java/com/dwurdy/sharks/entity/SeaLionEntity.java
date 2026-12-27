package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.AmphibiousControl;
import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.EscapeToLandGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.Nearby;
import com.dwurdy.sharks.entity.behavior.SeaLionPlay;
import com.dwurdy.sharks.entity.behavior.Sprint;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksItemTags;
import com.dwurdy.sharks.init.DwurdySharksModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** The sea lion. It rests and plays on the shore, hunts in the water, and heads for land when a big shark comes. */
public class SeaLionEntity extends BreedingAnimal {
   private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(SeaLionEntity.class, EntityDataSerializers.INT);
   private static final String POSE_TAG = "IdleVariant";
   private static final int LOOKS_AROUND = 1;
   private static final int DANCES = 2;
   private static final RawAnimation LOOK_AROUND = Animations.loop("idle2");
   private static final RawAnimation DANCE = Animations.loop("dance");
   private static final int INTERVAL_TICKS = 10;
   private static final double DANGER_RANGE = 6.0;
   private static final float SPEED_ON_LAND = 0.133F;
   private int poseTicks;

   public SeaLionEntity(EntityType<SeaLionEntity> type, Level level) {
      super(type, level, 1);
      this.moveControl = new AmphibiousControl(this, SPEED_ON_LAND);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.5, 10.0, 4.0, 16.0).add(Attributes.ARMOR, 2.0);
   }

   @Override
   public String defaultTexture() {
      return "sea_lion";
   }

   @Override
   protected float bodyScale() {
      return 1.0F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new EscapeToLandGoal(this, 1.2, DANGER_RANGE, DwurdySharksEntityTypeTags.HUNTS_SEA_LIONS));
      this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, LivingEntity.class, other -> other.getType().is(DwurdySharksEntityTypeTags.SEA_LION_FEARS),
         (float)DANGER_RANGE, 1.0, 1.2, EntitySelector.NO_CREATIVE_OR_SPECTATOR::test));
      this.goalSelector.addGoal(18, new PanicGoal(this, 1.0));
      this.goalSelector.addGoal(19, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(20, new TemptGoal(this, 1.0, Ingredient.of(Items.COD), false));
      this.goalSelector.addGoal(21, new FollowParentGoal(this, 1.0));
      this.goalSelector.addGoal(22, new BiteGoal(this, 1.0));
      this.goalSelector.addGoal(23, new RandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(24, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(23, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(25, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.SEA_LION_PREY));
   }

   @Override
   protected void behave() {
      if (Nearby.isTurnOf(this, INTERVAL_TICKS)) {
         LivingEntity prey = this.getTarget();
         Sprint.run(this, prey != null && prey.isAlive() && this.closerThan(prey, DANGER_RANGE) || this.isInWaterOrBubble() && this.isHunted(), 1);
      }
      if (--this.poseTicks <= 0) {
         this.changePose();
      }
      if (!EatDroppedFood.tickOwnDiet(this, food -> food.is(DwurdySharksItemTags.SEA_LION_FOOD)) && DwurdySharksConfig.SEA_LIONS_PLAY.get()) {
         SeaLionPlay.tick(this);
      }
   }

   private boolean isHunted() {
      return !this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(DANGER_RANGE),
         other -> other.isAlive() && other.getType().is(DwurdySharksEntityTypeTags.HUNTS_SEA_LIONS)).isEmpty();
   }

   /** Mostly it just lies there, sometimes it looks around or dances. Only seen while it rests on land. */
   private void changePose() {
      int dice = this.random.nextInt(10);
      int pose = dice < 6 ? 0 : dice < 8 ? LOOKS_AROUND : DANCES;
      this.poseTicks = pose == 0 ? 120 + this.random.nextInt(80) : 60 + this.random.nextInt(40);
      this.entityData.set(POSE, pose);
   }

   @Override
   protected PathNavigation createNavigation(Level level) {
      return new AmphibiousPathNavigation(this, level);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      // Climbs out of the water onto a block that is higher than the surface.
      if (!this.level().isClientSide() && this.isInWater() && this.horizontalCollision && !this.getNavigation().isDone()) {
         Vec3 motion = this.getDeltaMovement();
         this.setDeltaMovement(motion.x, Math.max(motion.y, 0.35), motion.z);
      }
   }

   @Override
   public boolean isFood(ItemStack stack) {
      return stack.is(Items.COD);
   }

   @Override
   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(POSE, 0);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt(POSE_TAG, this.entityData.get(POSE));
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.entityData.set(POSE, tag.getInt(POSE_TAG));
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return DwurdySharksModSounds.SEA_LION_AMBIENT.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return DwurdySharksModSounds.SEA_LION_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return DwurdySharksModSounds.SEA_LION_DEATH.get();
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      if (this.isInWaterOrBubble() || !this.onGround()) {
         return Animations.SWIM;
      } else if (Animations.isMoving(state)) {
         return Animations.WALK;
      }
      return switch (this.entityData.get(POSE)) {
         case LOOKS_AROUND -> LOOK_AROUND;
         case DANCES -> DANCE;
         default -> Animations.IDLE;
      };
   }
}
