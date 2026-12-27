package com.dwurdy.sharks.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;

/** What it does is in {@link com.dwurdy.sharks.entity.behavior.SeekingTrident}. */
public class SeekingEnchantment extends Enchantment {
   public SeekingEnchantment() {
      super(Enchantment.Rarity.RARE, EnchantmentCategory.TRIDENT, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
   }

   @Override
   public int getMinCost(int level) {
      return 18 + 8 * (level - 1);
   }

   @Override
   public int getMaxCost(int level) {
      return 50;
   }

   @Override
   public int getMaxLevel() {
      return 3;
   }

   /** A trident with Riptide is never thrown. */
   @Override
   protected boolean checkCompatibility(Enchantment other) {
      return other != Enchantments.RIPTIDE && super.checkCompatibility(other);
   }
}
