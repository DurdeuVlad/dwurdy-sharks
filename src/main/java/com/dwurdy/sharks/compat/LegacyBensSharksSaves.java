package com.dwurdy.sharks.compat;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.init.DwurdySharksModGameRules;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * What a world of Ben's Sharks keeps outside the registries: its game rule and the advancements of the players.
 *
 * <p>The game leaves out names it does not know on the next save, so both are found only until then.
 */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public final class LegacyBensSharksSaves {
   private static final String AGGRESSIVE_SHARKS = "aggressiveSharks";

   private LegacyBensSharksSaves() {
   }

   @SubscribeEvent
   public static void onServerAboutToStart(ServerAboutToStartEvent event) {
      // In singleplayer the game has already written level.dat again at this point, which made the original level.dat_old.
      for (LevelResource name : List.of(LevelResource.LEVEL_DATA_FILE, LevelResource.OLD_LEVEL_DATA_FILE)) {
         Path file = event.getServer().getWorldPath(name);
         if (Files.isRegularFile(file)) {
            try {
               CompoundTag rules = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompound("Data").getCompound("GameRules");
               if (applyGameRule(rules, event.getServer())) {
                  return;
               }
            } catch (IOException e) {
               DwurdySharksMod.LOGGER.error("Could not read the shark game rule of the older world from {}", file, e);
            }
         }
      }
   }

   /** @return whether the rule was there */
   public static boolean applyGameRule(CompoundTag saved, MinecraftServer server) {
      if (!saved.contains(AGGRESSIVE_SHARKS, Tag.TAG_STRING)) {
         return false;
      }
      boolean value = Boolean.parseBoolean(saved.getString(AGGRESSIVE_SHARKS));
      server.getWorldData().getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(value, server);
      DwurdySharksMod.LOGGER.info("Kept game rule {} = {} from the older world", AGGRESSIVE_SHARKS, value);
      return true;
   }

   @SubscribeEvent
   public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Path file = player.server.getWorldPath(LevelResource.PLAYER_ADVANCEMENTS_DIR).resolve(player.getStringUUID() + ".json");
         try {
            if (renameAdvancements(file)) {
               player.getAdvancements().reload(player.server.getAdvancements());
            }
         } catch (IOException e) {
            DwurdySharksMod.LOGGER.error("Could not carry over the shark advancements in {}", file, e);
         }
      }
   }

   /** @return whether the file held advancements of Ben's Sharks */
   public static boolean renameAdvancements(Path file) throws IOException {
      if (!Files.isRegularFile(file)) {
         return false;
      }
      String saved = Files.readString(file);
      String renamed = saved.replace('"' + LegacyBensSharksIds.NAMESPACE + ':', '"' + DwurdySharksMod.MODID + ':');
      if (renamed.equals(saved)) {
         return false;
      }
      Files.writeString(file, renamed);
      return true;
   }
}
