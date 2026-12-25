package net.mcreator.sharks.item;

import java.util.Map;
import javax.annotation.Nullable;
import net.mcreator.sharks.DwurdySharksMod;
import net.mcreator.sharks.init.DwurdySharksItemTags;
import net.mcreator.sharks.procedures.JaggedHelmetTickEventProcedure;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

public class JaggedItem extends Item {
   private static final ArmorMaterial MATERIAL = new ArmorMaterial(
      33,
      Map.of(ArmorType.BOOTS, 3, ArmorType.LEGGINGS, 6, ArmorType.CHESTPLATE, 8, ArmorType.HELMET, 3, ArmorType.BODY, 8),
      50,
      SoundEvents.ARMOR_EQUIP_TURTLE,
      2.0F,
      0.1F,
      DwurdySharksItemTags.REPAIRS_JAGGED_ARMOR,
      ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, "jagged"))
   );

   public JaggedItem(ArmorType type, Properties properties) {
      super(properties.humanoidArmor(MATERIAL, type));
   }

   public static class Helmet extends JaggedItem {
      public Helmet(Properties properties) {
         super(ArmorType.HELMET, properties);
      }

      @Override
      public void inventoryTick(ItemStack itemstack, ServerLevel world, Entity entity, @Nullable EquipmentSlot slot) {
         if (slot == EquipmentSlot.HEAD && entity instanceof Player) {
            JaggedHelmetTickEventProcedure.execute(entity);
         }
      }
   }
}
