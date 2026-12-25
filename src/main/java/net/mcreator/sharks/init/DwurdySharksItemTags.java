package net.mcreator.sharks.init;

import net.mcreator.sharks.DwurdySharksMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class DwurdySharksItemTags {
   public static final TagKey<Item> REPAIRS_JAGGED_ARMOR = tag("repairs_jagged_armor");
   public static final TagKey<Item> REPAIRS_SHARK_TOOTH_CLUB = tag("repairs_shark_tooth_club");

   private DwurdySharksItemTags() {
   }

   private static TagKey<Item> tag(String path) {
      return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, path));
   }
}
