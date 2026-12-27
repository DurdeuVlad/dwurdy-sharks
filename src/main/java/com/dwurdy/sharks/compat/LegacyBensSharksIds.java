package com.dwurdy.sharks.compat;

import com.dwurdy.sharks.DwurdySharksMod;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Lets Dwurdy Sharks open worlds saved with Ben's Sharks (mod id {@code benssharks}).
 *
 * <p>Ben's Sharks and Dwurdy Sharks up to 1.2.8 registered everything under the {@code benssharks} namespace. Every
 * name of ours gets the old one as a registry alias, so mobs, blocks, items, effects, potions and sounds of such a world
 * are found, and saved under the new name from then on. An alias only counts while nobody registers the old name itself.
 */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public final class LegacyBensSharksIds {
   public static final String NAMESPACE = "benssharks";
   /** What Ben's Sharks called differently: the land mine before its version 1.2.5, the great white since 1.3.0. */
   public static final Map<String, String> RENAMED = Map.of(
      "land_mine_stepped_on", "land_mine_primed",
      "greatwhite_shark", "greatwhiteshark",
      "greatwhite_shark_spawn_egg", "greatwhiteshark_spawn_egg"
   );

   private LegacyBensSharksIds() {
   }

   public static void addAliases(DeferredRegister<?> registry) {
      registry.getEntries().forEach(entry -> {
         ResourceLocation id = entry.getId();
         registry.addAlias(old(id.getPath()), id);
         RENAMED.forEach((before, now) -> {
            if (now.equals(id.getPath())) {
               registry.addAlias(old(before), id);
            }
         });
      });
   }

   /** Enchantments come from data packs, so their registry is a new one for every world. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onServerAboutToStart(ServerAboutToStartEvent event) {
      Registry<Enchantment> enchantments = event.getServer().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
      for (String name : List.of("serrated", "seeking")) {
         enchantments.addAlias(old(name), ResourceLocation.fromNamespaceAndPath(DwurdySharksMod.MODID, name));
      }
   }

   private static ResourceLocation old(String path) {
      return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
   }
}
