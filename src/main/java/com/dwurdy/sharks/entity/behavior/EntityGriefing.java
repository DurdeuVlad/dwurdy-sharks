package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.init.DwurdySharksConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.ForgeEventFactory;

public final class EntityGriefing {
   private EntityGriefing() {
   }

   /** True on the server when the config, the mobGriefing gamerule and any protection mod let this entity change blocks. */
   public static boolean isAllowed(Entity entity) {
      return DwurdySharksConfig.MOBS_BREAK_BLOCKS.get() && entity.level() instanceof ServerLevel level && ForgeEventFactory.getMobGriefingEvent(level, entity);
   }
}
