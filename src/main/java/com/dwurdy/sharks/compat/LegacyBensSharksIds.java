package com.dwurdy.sharks.compat;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.init.DwurdySharksModBlockEntities;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryManager;

/**
 * Lets Dwurdy Sharks open worlds saved with Ben's Sharks (mod id {@code benssharks}).
 *
 * <p>Ben's Sharks and Dwurdy Sharks up to 1.2.8 registered everything under the {@code benssharks} namespace. Forge
 * records most registry ids of a world in level.dat, and when one is gone it fires {@link MissingMappingsEvent}. There
 * every old id with a counterpart of ours is remapped, so mobs, blocks and items keep existing. Ids with no counterpart
 * keep Forge's default handling (dropped with a warning).
 *
 * <p>Forge does not record block entities, so the event never names them. They get an alias of their own; without it the
 * items inside an old shark plush or land mine are lost.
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

   /** Listens on the mod event bus, see {@link DwurdySharksMod}. */
   public static void aliasBlockEntities(RegisterEvent event) {
      if (event.getRegistryKey().equals(ForgeRegistries.Keys.BLOCK_ENTITY_TYPES)) {
         // Only the class has addAlias on every Forge 47 version, the interface got it later.
         ForgeRegistry<?> registry = (ForgeRegistry<?>) event.getForgeRegistry();
         DwurdySharksModBlockEntities.REGISTRY.getEntries().forEach(entry -> registry.addAlias(old(entry.getId().getPath()), entry.getId()));
         registry.addAlias(old("land_mine_stepped_on"), DwurdySharksModBlockEntities.LAND_MINE_PRIMED.getId());
      }
   }

   private static ResourceLocation old(String path) {
      return new ResourceLocation(NAMESPACE, path);
   }

   @SubscribeEvent
   public static void onMissingMappings(MissingMappingsEvent event) {
      remapAll(event);
   }

   @SuppressWarnings("unchecked")
   private static <T> void remapAll(MissingMappingsEvent event) {
      ResourceKey<? extends Registry<T>> key = (ResourceKey<? extends Registry<T>>) event.getKey();
      // Mapping#getRegistry is the staging copy built from the world's own snapshot, which has
      // no dwurdysharks ids in a pure Ben's Sharks world; look targets up in the live registry.
      IForgeRegistry<T> registry = RegistryManager.ACTIVE.getRegistry(key.location());
      if (registry == null) {
         return;
      }
      int remapped = 0;
      for (MissingMappingsEvent.Mapping<T> mapping : event.getMappings(key, NAMESPACE)) {
         ResourceLocation target = new ResourceLocation(DwurdySharksMod.MODID, RENAMED.getOrDefault(mapping.getKey().getPath(), mapping.getKey().getPath()));
         T value = registry.containsKey(target) ? registry.getValue(target) : null;
         if (value != null) {
            mapping.remap(value);
            remapped++;
         }
      }
      if (remapped > 0) {
         DwurdySharksMod.LOGGER.info("Remapped {} legacy benssharks ids in {} to dwurdysharks", remapped, key.location());
      }
   }
}
