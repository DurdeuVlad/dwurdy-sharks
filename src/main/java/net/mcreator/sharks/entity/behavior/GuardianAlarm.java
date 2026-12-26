package net.mcreator.sharks.entity.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.phys.AABB;

/** Guardians see a newcomer as an intruder and turn on it, unless they are busy with something closer. */
public final class GuardianAlarm {
   private static final double RANGE = 25.0;

   private GuardianAlarm() {
   }

   public static void raise(EntityGetter level, LivingEntity newcomer) {
      AABB area = new AABB(newcomer.position(), newcomer.position()).inflate(RANGE);
      for (Guardian guardian : level.getEntitiesOfClass(Guardian.class, area)) {
         LivingEntity current = guardian.getTarget();
         if (current == null || guardian.distanceToSqr(newcomer) < guardian.distanceToSqr(current)) {
            guardian.setTarget(newcomer);
         }
      }
   }
}
