package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.init.DwurdySharksConfig;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** A shot that steers itself into a victim and bursts there. */
public abstract class HomingProjectile extends AbstractArrow implements ItemSupplier {
   private static final int SOUND_INTERVAL_TICKS = 4;
   private static final int SHIELD_WEAR = 3;
   private final int knockback;

   protected HomingProjectile(EntityType<? extends HomingProjectile> type, Level level, int knockback) {
      super(type, level);
      this.knockback = knockback;
   }

   /** The item it looks like. Asked for while the entity is still being made. */
   protected abstract Item looks();

   /** Whether this kind of shot looks for {@code candidate} at all. */
   protected boolean mayHunt(LivingEntity candidate) {
      return true;
   }

   /** Something was hit, and Minecraft has already done the damage of an arrow. Server only. */
   protected void onVictimHit(Entity victim) {
   }

   protected static <T extends HomingProjectile> T aim(T shot, LivingEntity shooter, double damage) {
      shot.setOwner(shooter);
      shot.setPos(shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ());
      shot.setSilent(true);
      shot.setBaseDamage(damage);
      return shot;
   }

   // ---- flight ----

   @Override
   public void tick() {
      super.tick();
      steer(this, this::mayHunt);
      if (this.inGround) {
         this.discard();
      }
   }

   /** Turns towards one victim per tick with a single search. */
   public static void steer(Projectile projectile, Predicate<LivingEntity> filter) {
      if (!(projectile.level() instanceof ServerLevel level) || projectile.isRemoved() || !(projectile.getOwner() instanceof LivingEntity owner)) {
         return;
      }
      level.sendParticles(ParticleTypes.GLOW_SQUID_INK, projectile.getX(), projectile.getY(), projectile.getZ(), 2, 0.01, 0.01, 0.01, 0.0);
      if (projectile.tickCount % SOUND_INTERVAL_TICKS == 0) {
         level.playSound(null, projectile.blockPosition(), SoundEvents.CONDUIT_DEACTIVATE, SoundSource.NEUTRAL, 0.1F, 2.0F);
      }

      LivingEntity target = findTarget(level, projectile, owner, filter);
      if (target == null) {
         return;
      }
      Vec3 path = target.getBoundingBox().getCenter().subtract(projectile.position());
      // Normalizing a zero-length path would give the projectile NaN motion.
      if (path.lengthSqr() > 1.0E-4) {
         projectile.setDeltaMovement(path.normalize());
         projectile.hasImpulse = true;
      }
   }

   @Nullable
   private static LivingEntity findTarget(ServerLevel level, Projectile projectile, LivingEntity owner, Predicate<LivingEntity> extraFilter) {
      double range = DwurdySharksConfig.HOMING_RANGE_BLOCKS.get();
      if (range <= 0.0) {
         return null;
      }
      if (owner instanceof Mob mob && mob.getTarget() != null && isValid(mob.getTarget(), owner)
         && mob.getTarget().distanceToSqr(projectile) <= range * range) {
         return mob.getTarget();
      }
      Vec3 heading = projectile.getDeltaMovement();
      LivingEntity best = null;
      double bestDistance = range * range;
      for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, projectile.getBoundingBox().inflate(range))) {
         double distance = candidate.distanceToSqr(projectile);
         if (distance < bestDistance && isValid(candidate, owner) && extraFilter.test(candidate)
            && candidate.getBoundingBox().getCenter().subtract(projectile.position()).dot(heading) >= 0.0) {
            best = candidate;
            bestDistance = distance;
         }
      }
      return best;
   }

   private static boolean isValid(LivingEntity candidate, LivingEntity owner) {
      if (candidate == owner || !candidate.isAlive() || candidate.isSpectator() || candidate instanceof ArmorStand
         || candidate.isAlliedTo(owner) || candidate.isPassengerOfSameVehicle(owner)) {
         return false;
      }
      if (candidate instanceof OwnableEntity pet && pet.getOwnerUUID() != null && pet.getOwnerUUID().equals(owner.getUUID())) {
         return false;
      }
      return !(candidate instanceof Player player)
         || !player.getAbilities().instabuild && !(owner instanceof Player attacker && !attacker.canHarmPlayer(player));
   }

   // ---- impact ----

   @Override
   protected void onHitEntity(EntityHitResult hit) {
      super.onHitEntity(hit);
      if (this.level() instanceof ServerLevel level) {
         this.onVictimHit(hit.getEntity());
         this.burst(level);
         wearShield(level, hit.getEntity());
         this.discard();
      }
   }

   @Override
   protected void onHitBlock(BlockHitResult hit) {
      super.onHitBlock(hit);
      if (this.level() instanceof ServerLevel level) {
         this.burst(level);
         this.discard();
      }
   }

   private void burst(ServerLevel level) {
      level.sendParticles(ParticleTypes.GLOW_SQUID_INK, this.getX(), this.getY(), this.getZ(), 10, 0.25, 0.25, 0.25, 0.25);
      level.sendParticles(ParticleTypes.GLOW_SQUID_INK, this.getX(), this.getY(), this.getZ(), 10, 1.0, 1.0, 1.0, 0.5);
      level.playSound(null, this.blockPosition(), SoundEvents.CONDUIT_ATTACK_TARGET, SoundSource.HOSTILE, 2.0F, 1.0F);
      level.playSound(null, this.blockPosition(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.HOSTILE, 1.0F, 1.0F);
      level.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.0F, 2.0F);
   }

   private static void wearShield(ServerLevel level, Entity target) {
      if (!(target instanceof LivingEntity living) || !living.isBlocking()) {
         return;
      }
      InteractionHand hand = living.getMainHandItem().is(Items.SHIELD) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
      ItemStack shield = living.getItemInHand(hand);
      if (shield.is(Items.SHIELD)) {
         shield.hurtAndBreak(SHIELD_WEAR, living, LivingEntity.getSlotForHand(hand));
         level.playSound(null, living.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 0.5F, 1.0F);
      }
   }

   /** Leaves no arrow sticking in the victim. */
   @Override
   protected void doPostHurtEffects(LivingEntity victim) {
      super.doPostHurtEffects(victim);
      victim.setArrowCount(victim.getArrowCount() - 1);
   }

   @Override
   protected void doKnockback(LivingEntity victim, DamageSource source) {
      double strength = (this.knockback + this.enchantedKnockback(victim, source)) * 0.6 * Math.max(0.0, 1.0 - victim.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
      Vec3 push = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(strength);
      if (push.lengthSqr() > 0.0) {
         victim.push(push.x, 0.1, push.z);
      }
   }

   private float enchantedKnockback(LivingEntity victim, DamageSource source) {
      ItemStack weapon = this.getWeaponItem();
      return weapon != null && this.level() instanceof ServerLevel level ? EnchantmentHelper.modifyKnockback(level, weapon, victim, source, 0.0F) : 0.0F;
   }

   // ---- looks ----

   @Override
   public ItemStack getItem() {
      return new ItemStack(this.looks());
   }

   @Override
   protected ItemStack getDefaultPickupItem() {
      return new ItemStack(this.looks());
   }
}
