package net.mcreator.sharks.procedures;

import net.mcreator.sharks.entity.AxodileEntity;
import net.mcreator.sharks.entity.GreaterAxodileEntity;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModEnchantments;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;

@EventBusSubscriber
public final class BleedingGlobalProcedure {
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
         wound(victim, DwurdySharksConfig.BITE_WOUND_SECONDS.get(), 0, true, false);
      }
      if (!source.isIndirect() && (victim instanceof AxodileEntity || victim instanceof GreaterAxodileEntity || wearsFullJaggedSet(victim))) {
         wound(attacker, DwurdySharksConfig.REFLECTED_WOUND_SECONDS.get(), 0, true, false);
      }
   }

   /** Switched off here rather than at every source, so potions and commands can't cause it either. */
   @SubscribeEvent
   public static void onEffectApplicable(MobEffectEvent.Applicable event) {
      if (event.getEffectInstance() != null && event.getEffectInstance().getEffect() == DwurdySharksModMobEffects.BLEEDING.get() && !canBleed(event.getEntity())) {
         event.setResult(Event.Result.DENY);
      }
   }

   public static boolean canBleed(LivingEntity entity) {
      return DwurdySharksConfig.BLEEDING_ENABLED.get() && (DwurdySharksConfig.PLAYERS_BLEED.get() || !(entity instanceof Player));
   }

   /** Makes {@code victim} bleed for the configured time; 0 seconds means this source causes no wound. */
   public static void wound(LivingEntity victim, int seconds, int amplifier, boolean ambient, boolean visible) {
      if (seconds > 0) {
         victim.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.BLEEDING.get(), seconds * 20, amplifier, ambient, visible));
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
