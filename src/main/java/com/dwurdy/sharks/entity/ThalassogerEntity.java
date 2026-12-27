package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.Despawn;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.AnimationTest;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.raid.Raid.RaiderType;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

/** The thalassoger, a raider that sends magic seeker sharks after its victims. */
public class ThalassogerEntity extends Raider implements RangedAttackMob, OceanAnimal {
   /** Named in META-INF/enumextensions.json: how many of them come with each wave of a raid. */
   public static final EnumProxy<RaiderType> RAIDER_TYPE = new EnumProxy<>(
      RaiderType.class, DwurdySharksModEntities.THALASSOGER, new int[]{0, 0, 1, 3, 3, 5, 5, 5});
   private static final AnimalVisuals.Slots SLOTS = new AnimalVisuals.Slots(
      SynchedEntityData.defineId(ThalassogerEntity.class, EntityDataSerializers.BOOLEAN),
      SynchedEntityData.defineId(ThalassogerEntity.class, EntityDataSerializers.STRING),
      SynchedEntityData.defineId(ThalassogerEntity.class, EntityDataSerializers.STRING));

   private final AnimalVisuals visuals = new AnimalVisuals(this, SLOTS);
   private static final RawAnimation CAST = Animations.loop("cast");

   public ThalassogerEntity(EntityType<ThalassogerEntity> type, Level level) {
      super(type, level);
      this.xpReward = 4;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.walker(0.3, 20.0, 3.0, 16.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.1);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.8));
      this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
      OceanGoals.flee(this, 4, 6.0F, 1.0, 1.2, MegalodonEntity.class, ShrakEntity.class, TigerSharkEntity.class);
      this.targetSelector.addGoal(7, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.THALASSOGER_PREY));
      this.goalSelector.addGoal(12, new FloatGoal(this));
      this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.25, 80, 24.0F) {
         /** Vanilla would still walk up to a victim that is no longer the target. */
         @Override
         public boolean canContinueToUse() {
            return this.canUse();
         }
      });
   }

   @Override
   public AnimalVisuals visuals() {
      return this.visuals;
   }

   @Override
   public String defaultTexture() {
      return "thalassoger";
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
   public void tick() {
      Despawn.tick(this);
      this.visuals.tick();
      super.tick();
   }

   @Override
   public void aiStep() {
      super.aiStep();
      this.updateSwingTime();
   }

   /** It glows for as long as it has a victim. */
   @Override
   public void setTarget(@Nullable LivingEntity target) {
      LivingEntity before = this.getTarget();
      super.setTarget(target);
      if (!(this.level() instanceof ServerLevel level)) {
         return;
      }
      if (this.getTarget() == null) {
         this.setTexture(this.defaultTexture());
      } else if (this.getTarget() != before) {
         this.setTexture("thalassoger_glow");
         level.sendParticles(ParticleTypes.GLOW_SQUID_INK, this.getX(), this.getY() + 1.5, this.getZ(), 8, 0.2, 0.2, 0.2, 0.075);
         level.playSound(null, this.blockPosition(), SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.HOSTILE, 2.0F, 1.0F);
      }
   }

   @Override
   public void performRangedAttack(LivingEntity target, float power) {
      this.setAnimation("shoot");
      SeekerSharkProjectileEntity.shoot(this, target);
   }

   @Override
   public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
      if (this.isAlive() && !this.isInvulnerableTo(level, source)) {
         this.setAnimation("hurt");
      }
      return super.hurtServer(level, source, amount);
   }

   @Override
   public void awardKillScore(Entity victim, DamageSource source) {
      super.awardKillScore(victim, source);
      if (victim instanceof ThalassogerEntity other) {
         other.setAnimation(AnimalVisuals.REST);
      }
   }

   @Override
   public void applyRaidBuffs(ServerLevel level, int wave, boolean unused) {
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.ILLUSIONER_AMBIENT;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.ILLUSIONER_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ILLUSIONER_DEATH;
   }

   @Override
   public SoundEvent getCelebrateSound() {
      return SoundEvents.EVOKER_CELEBRATE;
   }

   @Override
   public RawAnimation movementAnimation(AnimationTest<?> state) {
      if (this.isAggressive()) {
         return state.isMoving() ? CAST : Animations.IDLE;
      }
      return Animations.isMoving(state) ? Animations.WALK : Animations.IDLE;
   }

   @Override
   public int animationBlendTicks() {
      return 3;
   }

   @Override
   public boolean hasBiteAnimation() {
      return false;
   }
}
