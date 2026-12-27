package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.entity.OceanAnimal;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** A shark that is hit in the water bolts: it swims faster for half a minute. */
public final class Bolt {
   private static final int DURATION_TICKS = 600;

   private Bolt() {
   }

   public static boolean isRunning(LivingEntity shark) {
      return shark.hasEffect(MobEffects.DOLPHINS_GRACE);
   }

   public static <T extends LivingEntity & OceanAnimal> void start(T shark, String animation, int amplifier) {
      if (shark.isInWaterOrBubble()) {
         shark.visuals().playFor(animation, DURATION_TICKS);
         shark.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, DURATION_TICKS, amplifier, true, false));
      }
   }
}
