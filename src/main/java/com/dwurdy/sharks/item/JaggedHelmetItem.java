package com.dwurdy.sharks.item;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The helmet of the jagged armour. Whoever wears it breathes under water. */
public class JaggedHelmetItem extends Item {
   public JaggedHelmetItem(Properties properties) {
      super(properties);
   }

   @Override
   public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
      if (slot == EquipmentSlot.HEAD && entity instanceof Player player) {
         player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false));
      }
   }
}
