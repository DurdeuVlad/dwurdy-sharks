package com.dwurdy.sharks.compat;

import com.dwurdy.sharks.DwurdySharksMod;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;

/**
 * Carries the advancements of a player over from a world of Ben's Sharks. The game leaves out names it does not know on
 * the next save, so they are found only until then. {@link LegacyGameRules} does the same for the game rule.
 */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public final class LegacyBensSharksAdvancements {
   private LegacyBensSharksAdvancements() {
   }

   @SubscribeEvent
   public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Path file = player.level().getServer().getWorldPath(LevelResource.PLAYER_ADVANCEMENTS_DIR).resolve(player.getStringUUID() + ".json");
         try {
            if (renameAdvancements(file)) {
               player.getAdvancements().reload(player.level().getServer().getAdvancements());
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
