package net.mcreator.sharks.procedures;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public final class SharkAggroProcedure {
   private SharkAggroProcedure() {
   }

   /** Points {@code mob} at {@code candidate} if it has no target or the candidate is closer than the current one. */
   public static void considerTarget(Mob mob, LivingEntity candidate) {
      LivingEntity current = mob.getTarget();
      if (current == candidate || candidate == mob || mob.isAlliedTo(candidate)) {
         return;
      }
      if (current == null || !current.isAlive() || mob.distanceToSqr(candidate) < mob.distanceToSqr(current)) {
         mob.setTarget(candidate);
      }
   }
}
