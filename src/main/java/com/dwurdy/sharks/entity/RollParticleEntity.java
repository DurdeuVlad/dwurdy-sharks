package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.behavior.Despawn;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.AnimationTest;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.NeoForgeMod;

/** The ball a {@link GreaterAxodileEntity} rides while it rolls. It is gone as soon as nobody rides it, or soon after it touches water. */
public class RollParticleEntity extends PathfinderMob implements OceanAnimal {
   private static final AnimalVisuals.Slots SLOTS = new AnimalVisuals.Slots(
      SynchedEntityData.defineId(RollParticleEntity.class, EntityDataSerializers.BOOLEAN),
      SynchedEntityData.defineId(RollParticleEntity.class, EntityDataSerializers.STRING),
      SynchedEntityData.defineId(RollParticleEntity.class, EntityDataSerializers.STRING));

   private final AnimalVisuals visuals = new AnimalVisuals(this, SLOTS);
   private static final RawAnimation ROLL = Animations.loop("roll");
   private static final List<ResourceKey<DamageType>> IMMUNE_TO = List.of(
      DamageTypes.IN_FIRE, DamageTypes.FALL, DamageTypes.CACTUS, DamageTypes.DROWN, DamageTypes.LIGHTNING_BOLT, DamageTypes.EXPLOSION,
      DamageTypes.PLAYER_EXPLOSION, DamageTypes.TRIDENT, DamageTypes.FALLING_ANVIL, DamageTypes.DRAGON_BREATH, DamageTypes.WITHER,
      DamageTypes.WITHER_SKULL, NeoForgeMod.POISON_DAMAGE);
   private static final int TICKS_AFTER_WATER = 60;
   private int waterTicks;

   public RollParticleEntity(EntityType<RollParticleEntity> type, Level level) {
      super(type, level);
      this.xpReward = 0;
      this.setNoAi(true);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.walker(0.3, 0.0, 0.0, 64.0)
         .add(Attributes.STEP_HEIGHT, 4.6)
         .add(Attributes.KNOCKBACK_RESISTANCE, 4.0)
         .add(Attributes.ATTACK_KNOCKBACK, 2.5);
   }

   @Override
   public AnimalVisuals visuals() {
      return this.visuals;
   }

   @Override
   public String defaultTexture() {
      return "rollparticle";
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

   @Override
   public void baseTick() {
      super.baseTick();
      if (this.level().isClientSide()) {
         return;
      }
      if (this.waterTicks > 0 || this.isInWater()) {
         this.waterTicks++;
      }
      if (!this.isVehicle() || this.waterTicks >= TICKS_AFTER_WATER) {
         this.discard();
      }
   }

   /** Players, projectiles and most accidents can not hurt it, so that nobody stops the roll by breaking the ball. */
   @Override
   public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
      Entity direct = source.getDirectEntity();
      if (direct instanceof AbstractArrow || direct instanceof Player || direct instanceof AbstractThrownPotion || direct instanceof AreaEffectCloud) {
         return false;
      }
      return IMMUNE_TO.stream().noneMatch(source::is) && super.hurtServer(level, source, amount);
   }

   @Override
   public boolean ignoreExplosion(Explosion explosion) {
      return true;
   }

   @Override
   public boolean fireImmune() {
      return true;
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return super.getDefaultDimensions(pose).scale(0.1F);
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected void doPush(Entity other) {
   }

   @Override
   protected void pushEntities() {
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.MINECART_RIDING, 0.15F, 1.0F);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.MINECART_RIDING;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.MINECART_RIDING;
   }

   @Override
   public RawAnimation movementAnimation(AnimationTest<?> state) {
      return ROLL;
   }

   @Override
   public boolean hasBiteAnimation() {
      return false;
   }
}
