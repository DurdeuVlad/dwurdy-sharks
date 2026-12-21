package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Impact effects shared by the Maelstrom Bow's arrow and the Thalassoger's seeker shark. */
public final class HomingProjectileImpactProcedure {
   private static final int SHIELD_WEAR = 3;

   private HomingProjectileImpactProcedure() {
   }

   public static void hitBlock(Projectile projectile) {
      if (projectile.level() instanceof ServerLevel level) {
         burst(level, projectile);
         projectile.discard();
      }
   }

   public static void hitEntity(Projectile projectile, Entity target) {
      if (projectile.level() instanceof ServerLevel level) {
         burst(level, projectile);
         wearShield(level, target);
         projectile.discard();
      }
   }

   /** The seeker shark does no arrow damage; its bite is magic, credited to the Thalassoger, and stopped by a raised shield. */
   public static void hitEntityWithMagic(Projectile projectile, Entity target) {
      if (!(projectile.level() instanceof ServerLevel)) {
         return;
      }
      if (target instanceof LivingEntity living && !living.isBlocking()) {
         living.hurt(living.damageSources().indirectMagic(projectile, projectile.getOwner()), DwurdySharksConfig.SEEKER_SHARK_DAMAGE.get().floatValue());
      }
      hitEntity(projectile, target);
   }

   private static void burst(ServerLevel level, Projectile projectile) {
      level.sendParticles(ParticleTypes.GLOW_SQUID_INK, projectile.getX(), projectile.getY(), projectile.getZ(), 10, 0.25, 0.25, 0.25, 0.25);
      level.sendParticles(ParticleTypes.GLOW_SQUID_INK, projectile.getX(), projectile.getY(), projectile.getZ(), 10, 1.0, 1.0, 1.0, 0.5);
      level.playSound(null, projectile.blockPosition(), SoundEvents.CONDUIT_ATTACK_TARGET, SoundSource.HOSTILE, 2.0F, 1.0F);
      level.playSound(null, projectile.blockPosition(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.HOSTILE, 1.0F, 1.0F);
      level.playSound(null, projectile.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 2.0F);
   }

   private static void wearShield(ServerLevel level, Entity target) {
      if (!(target instanceof LivingEntity living) || !living.isBlocking()) {
         return;
      }
      InteractionHand hand = living.getMainHandItem().is(Items.SHIELD) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
      ItemStack shield = living.getItemInHand(hand);
      if (shield.is(Items.SHIELD)) {
         shield.hurtAndBreak(SHIELD_WEAR, living, holder -> holder.broadcastBreakEvent(hand));
         level.playSound(null, living.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 0.5F, 1.0F);
      }
   }
}
