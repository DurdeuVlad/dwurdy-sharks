package net.mcreator.sharks.entity.behavior;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Hands out advancements for things vanilla triggers can't see. */
public final class Advancements {
   private Advancements() {
   }

   /** Completes the advancement for the player. Does nothing on the client, or if a data pack removed the advancement. */
   public static void award(Player player, String id) {
      if (!(player instanceof ServerPlayer serverPlayer)) {
         return;
      }
      AdvancementHolder advancement = serverPlayer.server.getAdvancements().get(ResourceLocation.parse(id));
      if (advancement != null) {
         for (String criterion : serverPlayer.getAdvancements().getOrStartProgress(advancement).getRemainingCriteria()) {
            serverPlayer.getAdvancements().award(advancement, criterion);
         }
      }
   }
}
