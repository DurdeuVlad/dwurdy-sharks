package com.dwurdy.sharks.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The helmet of the jagged armour. Whoever wears it breathes under water. */
public class JaggedHelmetItem extends JaggedArmorItem {
   public JaggedHelmetItem(Properties properties) {
      super(Type.HELMET, properties);
   }

   @Override
   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, level, entity, slot, selected);
      if (!level.isClientSide() && entity instanceof Player player && player.getItemBySlot(EquipmentSlot.HEAD) == stack) {
         player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false));
      }
   }
}
