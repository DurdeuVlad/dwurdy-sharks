package com.dwurdy.sharks.entity;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;

/** A young animal of the same species as its parent. */
final class Offspring {
   private Offspring() {
   }

   @Nullable
   static AgeableMob of(AgeableMob parent, ServerLevel level) {
      if (!(parent.getType().create(level, EntitySpawnReason.BREEDING) instanceof AgeableMob young)) {
         return null;
      }
      young.finalizeSpawn(level, level.getCurrentDifficultyAt(young.blockPosition()), EntitySpawnReason.BREEDING, null);
      return young;
   }
}
