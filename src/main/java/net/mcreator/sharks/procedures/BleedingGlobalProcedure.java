package net.mcreator.sharks.procedures;

import net.mcreator.sharks.entity.AxodileEntity;
import net.mcreator.sharks.entity.GreaterAxodileEntity;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModEnchantments;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

@EventBusSubscriber
public final class BleedingGlobalProcedure {
   private static final int WOUND_TICKS = 200;
   private static final int REFLECTED_WOUND_TICKS = 100;

   private BleedingGlobalProcedure() {
   }

   @SubscribeEvent
   public static void onEntityAttacked(LivingAttackEvent event) {
      LivingEntity victim = event.getEntity();
      DamageSource source = event.getSource();
      if (victim.level().isClientSide() || !(source.getEntity() instanceof LivingEntity attacker)) {
         return;
      }
      if (attacker.getType().is(DwurdySharksEntityTypeTags.CAUSES_BLEEDING) || hasSerratedWeapon(attacker)) {
         victim.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.BLEEDING.get(), WOUND_TICKS, 0, true, false));
      }
      if (!source.isIndirect() && (victim instanceof AxodileEntity || victim instanceof GreaterAxodileEntity || wearsFullJaggedSet(victim))) {
         attacker.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.BLEEDING.get(), REFLECTED_WOUND_TICKS, 0, true, false));
      }
   }

   private static boolean hasSerratedWeapon(LivingEntity attacker) {
      ItemStack weapon = attacker.getMainHandItem();
      return weapon.getEnchantmentLevel(DwurdySharksModEnchantments.SERRATED.get()) > 0
         && (weapon.is(ItemTags.SWORDS) || weapon.is(ItemTags.AXES)
            || weapon.getItem() instanceof SwordItem || weapon.getItem() instanceof AxeItem || weapon.getItem() instanceof TridentItem);
   }

   private static boolean wearsFullJaggedSet(LivingEntity entity) {
      return entity.getItemBySlot(EquipmentSlot.HEAD).is(DwurdySharksModItems.JAGGED_HELMET.get())
         && entity.getItemBySlot(EquipmentSlot.CHEST).is(DwurdySharksModItems.JAGGED_CHESTPLATE.get())
         && entity.getItemBySlot(EquipmentSlot.LEGS).is(DwurdySharksModItems.JAGGED_LEGGINGS.get())
         && entity.getItemBySlot(EquipmentSlot.FEET).is(DwurdySharksModItems.JAGGED_BOOTS.get());
   }
}
