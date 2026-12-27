package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.entity.behavior.BiteDamage;
import com.dwurdy.sharks.entity.behavior.BiteSound;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

/** Everything this mod does when one creature hurts another. One listener, so the order is written down here. */
@EventBusSubscriber
public final class Combat {
   private Combat() {
   }

   @SubscribeEvent
   public static void onIncomingDamage(LivingAttackEvent event) {
      LivingEntity victim = event.getEntity();
      if (victim.level().isClientSide() || !(event.getSource().getEntity() instanceof LivingEntity attacker)) {
         return;
      }
      Wounds.biteOrReflect(victim, attacker, !event.getSource().isIndirect());
      Parasites.attachBiter(victim, attacker);
      Wounds.biteWithJaws(victim, attacker);
      Parasites.attachFromHand(victim, attacker);
      BiteSound.play(attacker);
      BiteDamage.ignoreArmor(event);
      if (!event.isCanceled()) {
         Wounds.stabWithSpetum(victim, attacker);
      }
   }

   @SubscribeEvent
   public static void onHurt(LivingHurtEvent event) {
      BiteDamage.scale(event);
   }
}
