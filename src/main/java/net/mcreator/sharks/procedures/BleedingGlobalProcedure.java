package net.mcreator.sharks.procedures;

import net.mcreator.sharks.entity.AxodileEntity;
import net.mcreator.sharks.entity.GreaterAxodileEntity;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber
public final class BleedingGlobalProcedure {
   private static final ResourceKey<Enchantment> SERRATED =
      ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("dwurdysharks", "serrated"));
   private static final int WOUND_TICKS = 200;
   private static final int REFLECTED_WOUND_TICKS = 100;

   private BleedingGlobalProcedure() {
   }

   @SubscribeEvent
   public static void onEntityAttacked(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      DamageSource source = event.getSource();
      if (victim.level().isClientSide() || !(source.getEntity() instanceof LivingEntity attacker)) {
         return;
      }
      if (attacker.getType().is(DwurdySharksEntityTypeTags.CAUSES_BLEEDING) || hasSerratedWeapon(attacker)) {
         victim.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.BLEEDING, WOUND_TICKS, 0, true, false));
      }
      if (source.isDirect() && (victim instanceof AxodileEntity || victim instanceof GreaterAxodileEntity || wearsFullJaggedSet(victim))) {
         attacker.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.BLEEDING, REFLECTED_WOUND_TICKS, 0, true, false));
      }
   }

   private static boolean hasSerratedWeapon(LivingEntity attacker) {
      ItemStack weapon = attacker.getMainHandItem();
      if (weapon.isEmpty() || !weapon.isEnchanted()) {
         return false;
      }
      // A data pack may remove the enchantment, so its absence must not be an error.
      return attacker.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(SERRATED)
         .filter(serrated -> weapon.getEnchantmentLevel(serrated) > 0)
         .isPresent()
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
