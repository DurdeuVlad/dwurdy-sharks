package net.mcreator.sharks.init;

import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DwurdySharksModArmorMaterials {
   public static final DeferredRegister<ArmorMaterial> REGISTRY = DeferredRegister.create(Registries.ARMOR_MATERIAL, "dwurdysharks");
   public static final int JAGGED_DURABILITY = 33;
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> JAGGED = REGISTRY.register("jagged", () -> new ArmorMaterial(
      Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8, ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3, ArmorItem.Type.BODY, 8),
      50,
      SoundEvents.ARMOR_EQUIP_TURTLE,
      () -> Ingredient.of(DwurdySharksModItems.AXOSCUTE.get()),
      List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("dwurdysharks", "jaggedarmor_"))),
      2.0F,
      0.1F));

   private DwurdySharksModArmorMaterials() {
   }
}
