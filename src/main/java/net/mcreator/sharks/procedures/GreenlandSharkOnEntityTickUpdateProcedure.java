package net.mcreator.sharks.procedures;

import net.mcreator.sharks.entity.GreenlandSharkEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;

public class GreenlandSharkOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity instanceof GreenlandSharkEntity && !entity.isInWater()) {
            DryoutProcedure.dryTick(entity);
         } else if (entity.isInWater() && entity instanceof LivingEntity _entity) {
            DryoutProcedure.wetTick(_entity);
         }
      }
   }
}
