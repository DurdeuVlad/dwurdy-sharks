package net.mcreator.sharks.entity.behavior;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/** Looks for things around an animal. */
public final class Nearby {
   private Nearby() {
   }

   /** Slow checks run every {@code interval} ticks, on a different tick for each animal so that a crowd never searches at once. */
   public static boolean isTurnOf(Entity animal, int interval) {
      return (animal.tickCount + animal.getId()) % interval == 0;
   }

   /** A cube with the given side length around the animal's position. */
   public static AABB cube(Entity animal, double side) {
      return AABB.ofSize(animal.position(), side, side, side);
   }

   @Nullable
   public static <T extends Entity> T closest(Entity animal, Class<T> type, double side, Predicate<? super T> filter) {
      return closest(animal, animal.level().getEntitiesOfClass(type, cube(animal, side), filter));
   }

   @Nullable
   static <T extends Entity> T closest(Entity animal, List<T> candidates) {
      T best = null;
      double bestDistance = Double.MAX_VALUE;
      for (T candidate : candidates) {
         double distance = candidate.distanceToSqr(animal);
         if (distance < bestDistance) {
            best = candidate;
            bestDistance = distance;
         }
      }
      return best;
   }
}
