package net.mcreator.sharks.procedures;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.ForgeEventFactory;

public final class EntityGriefing {
   private EntityGriefing() {
   }

   /** True on the server when the mobGriefing gamerule, or a protection mod, lets this entity change blocks. */
   public static boolean isAllowed(Entity entity) {
      return entity.level() instanceof ServerLevel level && ForgeEventFactory.getMobGriefingEvent(level, entity);
   }
}
