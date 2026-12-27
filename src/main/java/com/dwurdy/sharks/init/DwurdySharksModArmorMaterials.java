package com.dwurdy.sharks.init;

import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class DwurdySharksModArmorMaterials {
   private static final int DURABILITY = 33;
   public static final ArmorMaterial JAGGED = new ArmorMaterial(
      DURABILITY,
      Map.of(ArmorType.HELMET, 3, ArmorType.CHESTPLATE, 8, ArmorType.LEGGINGS, 6, ArmorType.BOOTS, 3, ArmorType.BODY, 8),
      50,
      SoundEvents.ARMOR_EQUIP_TURTLE,
      2.0F,
      0.1F,
      DwurdySharksItemTags.REPAIRS_JAGGED_ARMOR,
      ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("dwurdysharks", "jagged")));

   private DwurdySharksModArmorMaterials() {
   }
}
