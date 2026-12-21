package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;

/** A full chainmail suit stops bleeding altogether. */
@EventBusSubscriber
public final class BleedingImmunityProcedure {
   private BleedingImmunityProcedure() {
   }

   @SubscribeEvent
   public static void onEntityTick(LivingTickEvent event) {
      LivingEntity living = event.getEntity();
      if (!living.level().isClientSide()
         && living.hasEffect(DwurdySharksModMobEffects.BLEEDING.get())
         && living.getItemBySlot(EquipmentSlot.HEAD).is(Items.CHAINMAIL_HELMET)
         && living.getItemBySlot(EquipmentSlot.CHEST).is(Items.CHAINMAIL_CHESTPLATE)
         && living.getItemBySlot(EquipmentSlot.LEGS).is(Items.CHAINMAIL_LEGGINGS)
         && living.getItemBySlot(EquipmentSlot.FEET).is(Items.CHAINMAIL_BOOTS)) {
         living.removeEffect(DwurdySharksModMobEffects.BLEEDING.get());
      }
   }
}
