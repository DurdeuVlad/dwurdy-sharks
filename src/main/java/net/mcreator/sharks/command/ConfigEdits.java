package net.mcreator.sharks.command;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.FileConfig;
import com.electronwill.nightconfig.core.file.FileNotFoundAction;
import com.electronwill.nightconfig.core.file.FileWatcher;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.toml.TomlParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.FileTime;
import javax.annotation.Nullable;
import net.mcreator.sharks.DwurdySharksMod;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.procedures.ConfigAttributeProcedure;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Settings changed while the server runs, by command or by editing the file. Everything happens on the server thread.
 *
 * <p>Forge reads a changed file on a thread of its own, and empties the config before it fills it again. A command
 * that saves in that moment writes a half empty file, and every setting that is missing goes back to its default.
 * So Forge no longer watches this file; the server looks for a newer one itself, once a second.
 */
@EventBusSubscriber
public final class ConfigEdits {
   private static final int CHECK_INTERVAL_TICKS = 20;
   @Nullable
   private static FileConfig file;
   @Nullable
   private static FileTime known;
   @Nullable
   private static FileTime candidate;
   private static boolean changed;

   private ConfigEdits() {
   }

   /** Called when the config of a world was loaded. On a client that joined a server there is no file. */
   public static void watch(Object config) {
      file = null;
      known = null;
      candidate = null;
      if (config instanceof FileConfig loaded) {
         try {
            FileWatcher.defaultInstance().setWatch(loaded.getNioPath(), () -> {
            });
            file = loaded;
         } catch (IOException e) {
            DwurdySharksMod.LOGGER.warn("Edits of {} count only after a restart", loaded.getNioPath(), e);
         }
      }
   }

   /** Counts at once; Forge writes the file along with it. */
   static void set(ForgeConfigSpec.ConfigValue<Object> setting, Object value) {
      reloadIfEdited(true);
      setting.set(value);
      known = modified();
      changed = true;
   }

   @SubscribeEvent
   public static void onServerTick(TickEvent.ServerTickEvent event) {
      if (event.phase != TickEvent.Phase.END) {
         return;
      }
      MinecraftServer server = event.getServer();
      if (server.getTickCount() % CHECK_INTERVAL_TICKS == 0) {
         reloadIfEdited(false);
      }
      if (changed) {
         changed = false;
         ConfigAttributeProcedure.applyToLoaded(server);
      }
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      watch(null);
      changed = false;
   }

   /** @param now false waits until the file has stayed the same for one interval, in case an editor is still writing */
   private static void reloadIfEdited(boolean now) {
      FileTime modified = modified();
      if (modified == null || modified.equals(known)) {
         return;
      }
      if (known == null) {
         // Forge saves once more right after loading.
         known = modified;
      } else if (now || modified.equals(candidate)) {
         known = modified;
         reload();
         known = modified();
      } else {
         candidate = modified;
      }
   }

   private static void reload() {
      try {
         CommentedConfig edited = new TomlParser().parse(file.getNioPath(), FileNotFoundAction.THROW_ERROR);
         DwurdySharksConfig.SPEC.correct(edited, (action, path, wrong, corrected) -> DwurdySharksMod.LOGGER.warn(
            "{} in {} does not fit and was set to {}", String.join(".", path), file.getNioPath(), corrected), null);
         file.load();
      } catch (ParsingException e) {
         DwurdySharksMod.LOGGER.warn("{} can't be read, the settings stay as they were: {}", file.getNioPath(), e.getMessage());
         return;
      }
      if (!DwurdySharksConfig.SPEC.isCorrect((CommentedConfig)file)) {
         DwurdySharksConfig.SPEC.correct((CommentedConfig)file);
         file.save();
      }
      DwurdySharksConfig.SPEC.afterReload();
      changed = true;
   }

   @Nullable
   private static FileTime modified() {
      try {
         return file == null ? null : Files.getLastModifiedTime(file.getNioPath());
      } catch (IOException e) {
         return null;
      }
   }
}
