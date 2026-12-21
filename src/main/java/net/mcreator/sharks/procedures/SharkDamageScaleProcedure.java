package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

@EventBusSubscriber
public final class SharkDamageScaleProcedure {
   private static final ResourceKey<DamageType> MEGALODON_BITE = ResourceKey.create(
      Registries.DAMAGE_TYPE, new ResourceLocation("dwurdysharks", "megalodon_bite"));

   private SharkDamageScaleProcedure() {
   }

   // NeoForge 1.21.1 does all of this in one LivingIncomingDamageEvent handler. On Forge 1.20.1 the
   // cancel-and-rehurt armor bypass has to run in LivingAttackEvent (start of hurt, before the
   // invulnerability timer is set) and the amount scaling in LivingHurtEvent (the event with setAmount).
   @SubscribeEvent
   public static void onAttack(LivingAttackEvent event) {
      Entity attacker = sharkAttacker(event.getSource());
      if (attacker == null || attacker.getType() != DwurdySharksModEntities.MEGALODON.get() || !DwurdySharksConfig.MEGALODON_ARMOR_BYPASS.get()) {
         return;
      }
      float damage = (float)(DwurdySharksConfig.MEGALODON_DAMAGE.get() * DwurdySharksConfig.damageMultiplier(attacker.getType()));
      event.setCanceled(true);
      DamageSource bypass = new DamageSource(
         event.getEntity().level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(MEGALODON_BITE),
         attacker, attacker);
      event.getEntity().hurt(bypass, damage);
   }

   @SubscribeEvent
   public static void onHurt(LivingHurtEvent event) {
      Entity attacker = sharkAttacker(event.getSource());
      if (attacker == null) {
         return;
      }
      double multiplier = DwurdySharksConfig.damageMultiplier(attacker.getType());
      if (attacker.getType() == DwurdySharksModEntities.MEGALODON.get()) {
         event.setAmount((float)(DwurdySharksConfig.MEGALODON_DAMAGE.get() * multiplier));
      } else {
         event.setAmount(event.getAmount() * (float)multiplier);
      }
   }

   private static Entity sharkAttacker(DamageSource source) {
      Entity attacker = source.getEntity();
      if (attacker == null || !attacker.getType().is(DwurdySharksEntityTypeTags.SHARKS) || source.is(MEGALODON_BITE)) {
         return null;
      }
      return attacker;
   }
}
