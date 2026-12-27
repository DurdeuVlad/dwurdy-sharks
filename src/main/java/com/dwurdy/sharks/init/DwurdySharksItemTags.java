package com.dwurdy.sharks.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class DwurdySharksItemTags {
   /** Dropped fish a shark minion picks up and stores. */
   public static final TagKey<Item> SHARK_MINION_COLLECTS = tag("shark_minion_collects");
   public static final TagKey<Item> SEA_LION_FOOD = tag("sea_lion_food");
   /** Dropped things a dolphin eats. */
   public static final TagKey<Item> DOLPHIN_SNACKS = tag("dolphin_snacks");
   /** Held items whose use never starts a dash with thresher charges. */
   public static final TagKey<Item> NO_THRESHER_DASH = tag("no_thresher_dash");

   private DwurdySharksItemTags() {
   }

   private static TagKey<Item> tag(String name) {
      return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("dwurdysharks", name));
   }
}
