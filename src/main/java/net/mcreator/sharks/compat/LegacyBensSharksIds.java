package net.mcreator.sharks.compat;

import net.mcreator.sharks.DwurdySharksMod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegistryManager;

/**
 * Lets Dwurdy Sharks load worlds saved with Ben's Sharks (mod id {@code benssharks}).
 *
 * <p>Ben's Sharks and Dwurdy Sharks up to 1.2.8 registered everything under the
 * {@code benssharks} namespace; Dwurdy Sharks 1.3.0 moved to {@code dwurdysharks} with the same
 * paths. Forge records every registry id a world uses in level.dat, and when one is gone it fires
 * {@link MissingMappingsEvent}. For each missing {@code benssharks:<path>} whose
 * {@code dwurdysharks:<path>} counterpart exists in the same registry (entity types, items,
 * blocks, block entities, mob effects, potions, sounds, enchantments), the old id is remapped, so
 * placed blocks, items in inventories and chests, and saved sharks keep existing. Ids with no
 * counterpart keep Forge's default handling (dropped with a warning), exactly as before.
 */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public final class LegacyBensSharksIds {
   public static final String LEGACY_NAMESPACE = "benssharks";

   private LegacyBensSharksIds() {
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
      for (MissingMappingsEvent.Mapping<T> mapping : event.getMappings(key, LEGACY_NAMESPACE)) {
         ResourceLocation target = new ResourceLocation(DwurdySharksMod.MODID, mapping.getKey().getPath());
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
