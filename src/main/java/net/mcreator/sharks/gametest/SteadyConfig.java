package net.mcreator.sharks.gametest;

import com.electronwill.nightconfig.core.file.FileWatcher;
import javax.annotation.Nullable;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;

/**
 * Game tests change a setting and read it back within one tick. NeoForge reads the saved file again on another
 * thread and can put the old value back in between. In the game the next tick repairs that, but a test has failed
 * by then, so the test server does not watch the file.
 */
public final class SteadyConfig {
   @Nullable
   private static ModConfig config;

   private SteadyConfig() {
   }

   public static void register(IEventBus modEventBus) {
      if (!GameTestHooks.isGametestEnabled()) {
         return;
      }
      modEventBus.addListener((ModConfigEvent.Loading event) -> {
         if (event.getConfig().getSpec() == DwurdySharksConfig.SPEC) {
            config = event.getConfig();
         }
      });
      NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
         if (config != null) {
            FileWatcher.defaultInstance().setWatch(config.getFullPath(), () -> {
            });
         }
      });
   }
}
