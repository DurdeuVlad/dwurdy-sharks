package com.dwurdy.sharks.init;

import com.dwurdy.sharks.DwurdySharksMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class DwurdySharksItemTags {
   public static final TagKey<Item> REPAIRS_JAGGED_ARMOR = tag("repairs_jagged_armor");
   public static final TagKey<Item> REPAIRS_SHARK_TOOTH_CLUB = tag("repairs_shark_tooth_club");
   /** Dropped fish a shark minion picks up and stores. */
   public static final TagKey<Item> SHARK_MINION_COLLECTS = tag("shark_minion_collects");
   public static final TagKey<Item> SEA_LION_FOOD = tag("sea_lion_food");
   /** Dropped things a dolphin eats. */
   public static final TagKey<Item> DOLPHIN_SNACKS = tag("dolphin_snacks");
   /** Held items whose use never starts a dash with thresher charges. */
   public static final TagKey<Item> NO_THRESHER_DASH = tag("no_thresher_dash");

   private DwurdySharksItemTags() {
   }

   private static TagKey<Item> tag(String path) {
      return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, path));
   }
}
