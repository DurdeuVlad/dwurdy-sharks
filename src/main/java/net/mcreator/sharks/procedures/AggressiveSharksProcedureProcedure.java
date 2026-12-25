package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksModGameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.server.level.ServerLevel;

public class AggressiveSharksProcedureProcedure {
   public static boolean execute(LevelAccessor world) {
      return world instanceof ServerLevel level && level.getGameRules().get(DwurdySharksModGameRules.AGGRESSIVE_SHARKS.get());
   }
}
