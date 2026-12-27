package com.dwurdy.sharks.item;

import com.dwurdy.sharks.client.ClientExtensions;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import java.util.function.Consumer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Armour set with shark teeth: as tough as diamond, and easier to enchant. */
public class JaggedArmorItem extends ArmorItem {
   private static final ArmorMaterial MATERIAL = new ArmorMaterial() {
      @Override
      public int getDurabilityForType(Type type) {
         return ArmorMaterials.DIAMOND.getDurabilityForType(type);
      }

      @Override
      public int getDefenseForType(Type type) {
         return ArmorMaterials.DIAMOND.getDefenseForType(type);
      }

      @Override
      public int getEnchantmentValue() {
         return 50;
      }

      @Override
      public SoundEvent getEquipSound() {
         return SoundEvents.ARMOR_EQUIP_TURTLE;
      }

      @Override
      public Ingredient getRepairIngredient() {
         return Ingredient.of(DwurdySharksModItems.AXOSCUTE.get());
      }

      /** Minecraft makes the file name out of it: textures/models/armor/jaggedarmor__layer_1.png. */
      @Override
      public String getName() {
         return "dwurdysharks:jaggedarmor_";
      }

      @Override
      public float getToughness() {
         return 2.0F;
      }

      @Override
      public float getKnockbackResistance() {
         return 0.1F;
      }
   };

   public JaggedArmorItem(Type type, Properties properties) {
      super(MATERIAL, type, properties);
   }

   @Override
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      // Called while the item is still being constructed, so it does not know yet which piece it is.
      consumer.accept(ClientExtensions.JAGGED_ARMOR);
   }
}
