package net.mcreator.sharks.entity;

import net.mcreator.sharks.DwurdySharksMod;
import net.mcreator.sharks.entity.ai.BiteGoal;
import net.mcreator.sharks.entity.ai.HuntPreyGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.entity.behavior.BoatRamming;
import net.mcreator.sharks.entity.behavior.EatDroppedFood;
import net.mcreator.sharks.entity.behavior.EntityGriefing;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The armoured greater axodile. On the ground it fights in a fixed rhythm: it shoots, hides in its shell and rolls. */
public class GreaterAxodileEntity extends SwimmingAnimal {
   private static final RawAnimation ROLL = Animations.loop("roll");
   private static final RawAnimation IDLE_ON_LAND = Animations.loop("idle_land");
   private static final String FIGHT_STEP_TAG = "IA";
   private static final int ROLL_TICKS = 300;

   public GreaterAxodileEntity(EntityType<GreaterAxodileEntity> type, Level level) {
      super(type, level, 10);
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
      this.goalSelector.addGoal(1, new BiteGoal(this, 1.5, 18.0625));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      OceanGoals.roam(this, 3);
      this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
      OceanGoals.watch(this, 5, 16.0F, Turtle.class);
      OceanGoals.flee(this, 6, 32.0F, 1.0, 1.2, MegalodonEntity.class);
      this.targetSelector.addGoal(7, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.GREATER_AXODILE_PREY));
   }

   @Override
   protected void behave() {
      if (this.onGround()) {
         this.fightOnGround();
      }
      if (this.isInWaterOrBubble()) {
         this.setAnimation(AnimalVisuals.REST);
      }
      this.breakIce();
      EatDroppedFood.tick(this);
      BoatRamming.tick(this);
   }

   /** The step only advances while there is a target. It is saved with the animal, as a number under an old name. */
   private void fightOnGround() {
      CompoundTag data = this.getPersistentData();
      if (this.getTarget() != null) {
         data.putDouble(FIGHT_STEP_TAG, data.getDouble(FIGHT_STEP_TAG) + 1.0);
      }
      switch ((int)data.getDouble(FIGHT_STEP_TAG)) {
         case 20 -> {
            for (int delay = 3; delay <= 12; delay += 3) {
               DwurdySharksMod.queueServerWork(delay, this::seal);
            }
         }
         case 60, 300 -> this.seal();
         case 180 -> this.hideAndRoll();
         case 230 -> {
            if (this.getVehicle() instanceof RollParticleEntity) {
               this.stopRiding();
            }
            this.setAnimation(AnimalVisuals.REST);
            this.seal();
         }
         case 360 -> data.putDouble(FIGHT_STEP_TAG, 0.0);
         default -> {
         }
      }
   }

   private void seal() {
      this.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.SEALING, 20, 0, true, false));
   }

   private void hideAndRoll() {
      this.setAnimation("hideshell");
      RollParticleEntity ball = DwurdySharksModEntities.ROLL_PARTICLE.get().spawn((ServerLevel)this.level(), this.blockPosition(), MobSpawnType.MOB_SUMMONED);
      // Another mod may refuse the spawn; then there is simply no roll this time.
      if (ball != null && this.startRiding(ball)) {
         ball.setDeltaMovement(Vec3.ZERO);
         this.setAnimation("roll");
         DwurdySharksMod.queueServerWork(ROLL_TICKS, this::stopRolling);
      }
   }

   private void stopRolling() {
      this.setAnimation(AnimalVisuals.REST);
      this.stopRiding();
   }

   private void breakIce() {
      if (!EntityGriefing.isAllowed(this)) {
         return;
      }
      for (double height = 0.5; height <= 2.0; height += 0.5) {
         BlockPos pos = BlockPos.containing(this.getX(), this.getY() + height, this.getZ());
         if (this.level().getBlockState(pos).is(BlockTags.ICE)) {
            this.level().destroyBlock(pos, false, this);
         }
      }
   }

   /** Arrows bounce off the shell. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      return !(source.getDirectEntity() instanceof AbstractArrow) && super.hurt(source, amount);
   }

   @Override
   public void awardKillScore(Entity victim, int score, DamageSource source) {
      super.awardKillScore(victim, score, source);
      this.stopRolling();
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
      if (this.isInWaterOrBubble()) {
         return Animations.SWIM;
      }
      return this.isVehicle() && state.isMoving() ? ROLL : IDLE_ON_LAND;
   }
}
