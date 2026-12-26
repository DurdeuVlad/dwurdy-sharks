package net.mcreator.sharks.procedures;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

/** Steers a projectile towards one target per tick with a single entity query. */
public final class HomingProjectileProcedure {
   private static final int SOUND_INTERVAL_TICKS = 4;

   private HomingProjectileProcedure() {
   }

   public static void execute(Projectile projectile, Predicate<LivingEntity> extraFilter) {
      if (!(projectile.level() instanceof ServerLevel level) || projectile.isRemoved()
         || !(projectile.getOwner() instanceof LivingEntity owner)) {
         return;
      }
      level.sendParticles(ParticleTypes.GLOW_SQUID_INK, projectile.getX(), projectile.getY(), projectile.getZ(), 2, 0.01, 0.01, 0.01, 0.0);
      if (projectile.tickCount % SOUND_INTERVAL_TICKS == 0) {
         level.playSound(null, projectile.blockPosition(), SoundEvents.CONDUIT_DEACTIVATE, SoundSource.NEUTRAL, 0.1F, 2.0F);
      }
      LivingEntity target = findTarget(level, projectile, owner, extraFilter);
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
}
