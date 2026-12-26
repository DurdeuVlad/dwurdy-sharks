package net.mcreator.sharks.command;

import java.util.LinkedHashMap;
import java.util.Map;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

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
   private static final Map<ModConfigSpec.ConfigValue<Object>, Object> RECENT = new LinkedHashMap<>();
   private static boolean unsaved;
   private static int ticksLeft;

   private ConfigEdits() {
   }

   static void set(ModConfigSpec.ConfigValue<Object> setting, Object value) {
      setting.set(value);
      RECENT.put(setting, value);
      unsaved = true;
      ticksLeft = GUARD_TICKS;
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (!RECENT.isEmpty()) {
         flush();
         if (--ticksLeft <= 0) {
            RECENT.clear();
         }
      }
   }

   /** Before NeoForge unloads the config of the world. */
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
