package com.dwurdy.sharks.compat;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.init.DwurdySharksModGameRules;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * Carries the shark game rules of a 1.20.1 or 1.21.1 world, Ben's Sharks included, over to their new names.
 *
 * <p>Minecraft 1.21.11 gave every game rule an id. Its world upgrade renames the vanilla rules and leaves the rules of
 * mods in the file under the old name, where the game ignores them and drops them on the next save. A server that had
 * turned aggressive sharks on would silently get peaceful ones, so the old values are read before that first save.
 */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public final class LegacyGameRules {
   private static final Map<String, Supplier<GameRule<Boolean>>> BOOLEANS = Map.of(
      "aggressiveSharks", DwurdySharksModGameRules.AGGRESSIVE_SHARKS, // Ben's Sharks
      "dwurdySharksAggressiveSharks", DwurdySharksModGameRules.AGGRESSIVE_SHARKS,
      "dwurdySharksEnforceCapForManualSpawns", DwurdySharksModGameRules.ENFORCE_CAP_FOR_MANUAL_SPAWNS
   );
   private static final Map<String, Supplier<GameRule<Integer>>> INTEGERS = Map.of(
      "dwurdySharksLargeSharkLocalCap", DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP,
      "dwurdySharksAmbientFishLocalCap", DwurdySharksModGameRules.AMBIENT_FISH_LOCAL_CAP,
      "dwurdySharksSpawnCapRadius", DwurdySharksModGameRules.SPAWN_CAP_RADIUS,
      "dwurdySharksLargeSharkGlobalCap", DwurdySharksModGameRules.LARGE_SHARK_GLOBAL_CAP,
      "dwurdySharksAmbientFishGlobalCap", DwurdySharksModGameRules.AMBIENT_FISH_GLOBAL_CAP
   );

   private LegacyGameRules() {
   }

   @SubscribeEvent
   public static void onServerAboutToStart(ServerAboutToStartEvent event) {
      Path file = event.getServer().getWorldPath(LevelResource.DATA).resolve("minecraft").resolve("game_rules.dat");
      if (!Files.isRegularFile(file)) {
         return;
      }
      try {
         apply(NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("data"), event.getServer());
      } catch (IOException e) {
         DwurdySharksMod.LOGGER.error("Could not read the shark game rules of the older world from {}", file, e);
      }
   }

   public static void apply(CompoundTag saved, MinecraftServer server) {
      BOOLEANS.forEach((name, rule) -> apply(saved, name, rule, Boolean::parseBoolean, server));
      INTEGERS.forEach((name, rule) -> apply(saved, name, rule, Integer::parseInt, server));
   }

   private static <T> void apply(CompoundTag saved, String oldName, Supplier<GameRule<T>> rule, Function<String, T> parse, MinecraftServer server) {
      saved.getString(oldName).ifPresent(value -> {
         try {
            server.getGameRules().set(rule.get(), parse.apply(value), server);
            DwurdySharksMod.LOGGER.info("Kept game rule {} = {} from the older world as {}", oldName, value, rule.get().getIdentifier());
         } catch (NumberFormatException e) {
            DwurdySharksMod.LOGGER.warn("Ignoring game rule {} of the older world: '{}' is not a number", oldName, value);
         }
      });
   }
}
