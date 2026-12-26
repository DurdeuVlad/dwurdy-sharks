package net.mcreator.sharks.command;

import java.util.LinkedHashMap;
import java.util.Map;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Settings changed by command. They count at once and are written to the file at the end of the tick, so a
 * function that changes twenty of them writes once.
 *
 * <p>The game also watches the file and loads it again after every write, on another thread. A setting changed
 * during that load would be lost, so each change is checked for a few seconds and repeated if it went missing.
 */
@EventBusSubscriber
public final class ConfigEdits {
   private static final int GUARD_TICKS = 60;
   private static final Map<ForgeConfigSpec.ConfigValue<Object>, Object> RECENT = new LinkedHashMap<>();
   private static boolean unsaved;
   private static int ticksLeft;

   private ConfigEdits() {
   }

   static void set(ForgeConfigSpec.ConfigValue<Object> setting, Object value) {
      setting.set(value);
      RECENT.put(setting, value);
      unsaved = true;
      ticksLeft = GUARD_TICKS;
   }

   @SubscribeEvent
   public static void onServerTick(TickEvent.ServerTickEvent event) {
      if (event.phase == TickEvent.Phase.END && !RECENT.isEmpty()) {
         flush();
         if (--ticksLeft <= 0) {
            RECENT.clear();
         }
      }
   }

   /** Before Forge unloads the config of the world. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onServerStopping(ServerStoppingEvent event) {
      flush();
      RECENT.clear();
   }

   private static void flush() {
      RECENT.forEach((setting, value) -> {
         if (!value.equals(setting.get())) {
            setting.set(value);
            unsaved = true;
         }
      });
      if (unsaved) {
         unsaved = false;
         DwurdySharksConfig.SPEC.save();
      }
   }
}
