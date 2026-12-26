package net.mcreator.sharks.entity.behavior;

import net.mcreator.sharks.init.DwurdySharksConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.EventHooks;

public final class EntityGriefing {
   private EntityGriefing() {
   }

   /** True on the server when the config, the mobGriefing gamerule and any protection mod let this entity change blocks. */
   public static boolean isAllowed(Entity entity) {
      return DwurdySharksConfig.MOBS_BREAK_BLOCKS.get() && entity.level() instanceof ServerLevel level && EventHooks.canEntityGrief(level, entity);
   }
}
