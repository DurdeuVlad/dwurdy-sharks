package com.dwurdy.sharks.entity.ai;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Throws an animal at its target, as makos and axodiles do. */
public final class Leap {
   private Leap() {
   }

   /** One jump: {@code forward} along the ground, towards the target, and {@code upward}. */
   public static void at(Mob animal, Entity target, double forward, double upward) {
      Vec3 way = target.position().subtract(animal.position()).multiply(1.0, 0.0, 1.0);
      way = way.lengthSqr() < 1.0E-4 ? Vec3.ZERO : way.normalize().scale(forward);
      animal.getNavigation().stop();
      animal.setDeltaMovement(way.x, upward, way.z);
      animal.hasImpulse = true;
      faceMotion(animal);
      animal.level().playSound(null, animal.blockPosition(), SoundEvents.DOLPHIN_JUMP, SoundSource.NEUTRAL, 1.0F, 1.0F);
   }

   /** Turns the animal to where it is flying or rolling. */
   static void faceMotion(Mob animal) {
      Vec3 motion = animal.getDeltaMovement();
      if (motion.horizontalDistanceSqr() > 0.01) {
         float yaw = (float)(Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90.0F;
         animal.setYRot(yaw);
         animal.setYBodyRot(yaw);
         animal.setYHeadRot(yaw);
      }
   }
}
