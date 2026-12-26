package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModGameRules;
import net.minecraft.world.entity.Entity;

public class AggressiveSharksProcedureProcedure {
   /** True when this shark may hunt players: the game rule is on and the config does not exempt its species. */
   public static boolean execute(Entity shark) {
      return shark.level().getLevelData().getGameRules().getBoolean(DwurdySharksModGameRules.AGGRESSIVE_SHARKS)
         && DwurdySharksConfig.huntsPlayers(shark.getType());
   }
}
