package net.mcreator.sharks.entity.behavior;

import net.mcreator.sharks.init.DwurdySharksConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;

public final class Despawn {
   private static final int CHECK_INTERVAL_TICKS = 40;

   private Despawn() {
   }

   public static void tick(Mob animal) {
      if (!animal.level().isClientSide() && Nearby.isTurnOf(animal, CHECK_INTERVAL_TICKS) && isDespawnEligible(animal)) {
         checkHardDespawn(animal);
      }
   }

   public static boolean isDespawnEligible(Mob mob) {
      return DwurdySharksConfig.isModEntity(mob.getType())
         && !mob.isPersistenceRequired()
         && !mob.hasCustomName()
         && !(mob instanceof TamableAnimal tamable && tamable.isTame());
   }

   public static void checkHardDespawn(Mob mob) {
      int distance = DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.get();
      if (distance <= 0 || mob.level().getNearestPlayer(mob, -1.0) == null) {
         return;
      }
      if (mob.level().getNearestPlayer(mob, distance) == null) {
         mob.discard();
      }
   }
}
