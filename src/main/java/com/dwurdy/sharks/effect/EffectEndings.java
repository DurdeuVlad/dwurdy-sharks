package com.dwurdy.sharks.effect;

import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/** Tells an effect with an ending that it is over. Not part of the interface, because this event bus can not call one. */
@EventBusSubscriber
public final class EffectEndings {
   private EffectEndings() {
   }

   @SubscribeEvent
   public static void onExpired(MobEffectEvent.Expired event) {
      end(event);
   }

   @SubscribeEvent
   public static void onRemove(MobEffectEvent.Remove event) {
      end(event);
   }

   private static void end(MobEffectEvent event) {
      if (event.getEffectInstance() != null && event.getEffectInstance().getEffect() instanceof HasEnding effect) {
         effect.onEnd(event.getEntity());
      }
   }
}
