package com.dwurdy.sharks.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class DwurdySharksBlockTags {
   /** Ground an angelshark hides in and digs up. */
   public static final TagKey<Block> ANGELSHARK_BURROWS_IN = tag("angelshark_burrows_in");

   public static final TagKey<Block> SEA_LIONS_SPAWN_ON = tag("sea_lions_spawn_on");

   private DwurdySharksBlockTags() {
   }

   private static TagKey<Block> tag(String name) {
      return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("dwurdysharks", name));
   }
}
