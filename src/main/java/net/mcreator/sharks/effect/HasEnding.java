package net.mcreator.sharks.effect;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/** An effect that does something when it runs out or is taken away. */
@EventBusSubscriber
public interface HasEnding {
   void onEnd(LivingEntity entity);

   @SubscribeEvent
   static void onExpired(MobEffectEvent.Expired event) {
      end(event);
   }

   @SubscribeEvent
   static void onRemove(MobEffectEvent.Remove event) {
      end(event);
   }

   private static void end(MobEffectEvent event) {
      if (event.getEffectInstance() != null && event.getEffectInstance().getEffect().value() instanceof HasEnding effect) {
         effect.onEnd(event.getEntity());
      }
   }
}
