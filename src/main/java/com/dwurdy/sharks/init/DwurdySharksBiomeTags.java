package com.dwurdy.sharks.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public final class DwurdySharksBiomeTags {
   public static final TagKey<Biome> SHARK_SPAWNING_OCEANS = TagKey.create(
      Registries.BIOME,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "shark_spawning_oceans")
   );
   /** The shores, where sea lions live and leopard sharks come close to land. */
   public static final TagKey<Biome> SHALLOWS = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("dwurdysharks", "shallows"));

   private DwurdySharksBiomeTags() {
   }
}
