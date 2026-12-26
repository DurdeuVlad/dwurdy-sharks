package net.mcreator.sharks.effect;

import net.mcreator.sharks.entity.behavior.BiteDamage;
import net.mcreator.sharks.entity.behavior.BiteSound;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Everything this mod does when one creature hurts another. One listener, so the order is written down here. */
@EventBusSubscriber
public final class Combat {
   private Combat() {
   }

   @SubscribeEvent
   public static void onIncomingDamage(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      if (victim.level().isClientSide() || !(event.getSource().getEntity() instanceof LivingEntity attacker)) {
         return;
      }
      Wounds.biteOrReflect(victim, attacker, event.getSource().isDirect());
      Parasites.attachBiter(victim, attacker);
      Wounds.biteWithJaws(victim, attacker);
      Parasites.attachFromHand(victim, attacker);
      BiteSound.play(attacker);
      BiteDamage.scale(event);
      if (!event.isCanceled()) {
         Wounds.stabWithSpetum(victim, attacker);
      }
   }
}
