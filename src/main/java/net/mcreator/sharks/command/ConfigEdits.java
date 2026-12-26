package net.mcreator.sharks.command;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.file.FileNotFoundAction;
import com.electronwill.nightconfig.core.file.FileWatcher;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.toml.TomlParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.mcreator.sharks.DwurdySharksMod;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.procedures.ConfigAttributeProcedure;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.config.ConfigFileTypeHandler;
import net.minecraftforge.fml.config.ModConfig;

/**
 * Settings changed while the server runs, by command or by editing the file. Everything happens on the server thread.
 *
 * <p>Forge reads a changed file on a thread of its own, and empties the config before it fills it again. A command
 * that saves in that moment writes a half empty file, and every setting that is missing goes back to its default.
 * The same can happen on the first start after an update, while Forge adds the new settings to the file.
 * So Forge never watches this file; the server looks for a newer one itself, once a second.
 */
@EventBusSubscriber
public final class ConfigEdits {
   private static final int CHECK_INTERVAL_TICKS = 20;
   /** The file watcher keeps the first watch of a file, so the one that Forge adds after reading it has no effect. */
   private static final ConfigFileTypeHandler UNWATCHED = new ConfigFileTypeHandler() {
      @Override
      public Function<ModConfig, CommentedFileConfig> reader(Path folder) {
         Function<ModConfig, CommentedFileConfig> reader = super.reader(folder);
         return config -> {
            Path path = folder.resolve(config.getFileName());
            try {
               FileWatcher.defaultInstance().setWatch(path, () -> {
               });
            } catch (IOException e) {
               DwurdySharksMod.LOGGER.warn("Forge also watches {}, which can reset settings on a busy server", path, e);
            }
            return reader.apply(config);
         };
      }
   };
   @Nullable
   private static CommentedFileConfig file;
   @Nullable
   private static FileTime known;
   @Nullable
   private static FileTime candidate;
   private static boolean changed;

   private ConfigEdits() {
   }

   /** Registers the settings like {@link ModLoadingContext#registerConfig}, but Forge does not watch their file. */
   public static void register() {
      ModContainer mod = ModLoadingContext.get().getActiveContainer();
      mod.addConfig(new ModConfig(ModConfig.Type.SERVER, DwurdySharksConfig.SPEC, mod) {
         @Override
         public ConfigFileTypeHandler getHandler() {
            return UNWATCHED;
         }
      });
   }

   /** Called when the config of a world was loaded. On a client that joined a server there is no file. */
   public static void loaded(@Nullable Object config) {
      file = config instanceof CommentedFileConfig fileConfig ? fileConfig : null;
      known = null;
      candidate = null;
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

   /**
    * Forge saves its copy of the settings over the file when a world closes. An edit from the last moments is taken in
    * first, or it would be undone. A file that can't be read is replaced, but kept beside it.
    */
   public static void unloading() {
      if (file != null && Files.exists(file.getNioPath())) {
         try {
            if (!parse().isEmpty()) {
               file.load();
            }
         } catch (ParsingException e) {
            ConfigFileTypeHandler.backUpConfig(file);
            DwurdySharksMod.LOGGER.warn("{} can't be read, so the settings in use were saved. The file as it was is kept beside it, ending in -1.toml.bak: {}",
               file.getNioPath(), e.getMessage());
         }
      }
      loaded(null);
      changed = false;
   }

   private static CommentedConfig parse() {
      return new TomlParser().parse(file.getNioPath(), FileNotFoundAction.THROW_ERROR);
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
         CommentedConfig edited = parse();
         if (edited.isEmpty()) {
            // An editor empties the file before it fills it, and on a busy server that can take a while.
            DwurdySharksMod.LOGGER.warn("{} is empty, the settings stay as they were", file.getNioPath());
            return;
         }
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
