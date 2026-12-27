package com.dwurdy.sharks.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * Serrated: the bleed-on-hit weapon enchantment. On 1.21.1 this is the data-driven
 * data/dwurdysharks/enchantment/serrated.json (weight 2, max level 1, cost 1..6,
 * mainhand, #enchantable/weapon, tradeable, on random loot, non-treasure). 1.20.1 has no
 * data-driven enchantments, so the same values live here. The bleed itself is applied
 * by {@link com.dwurdy.sharks.effect.Wounds}.
 */
public class SerratedEnchantment extends Enchantment {
   public SerratedEnchantment() {
      // Rarity.RARE has weight 2, the same as the 1.21.1 json.
      super(Enchantment.Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
   }

   @Override
   public int getMinCost(int level) {
      return 1 + 10 * (level - 1);
   }

   @Override
   public int getMaxCost(int level) {
      return 6 + 10 * (level - 1);
   }

   @Override
   public int getMaxLevel() {
      return 1;
   }

   @Override
   public boolean canEnchant(ItemStack stack) {
      // 1.21.1's #enchantable/weapon covers swords and axes; 1.20.1's WEAPON category is swords only.
      return stack.getItem() instanceof AxeItem || super.canEnchant(stack);
   }

   @Override
   public boolean isTreasureOnly() {
      return false;
   }

   @Override
   public boolean isTradeable() {
      return true;
   }

   @Override
   public boolean isDiscoverable() {
      return true;
   }
}
