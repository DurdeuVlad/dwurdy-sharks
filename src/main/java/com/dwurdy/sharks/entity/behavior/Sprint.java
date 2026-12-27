package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.entity.AnimalVisuals;
import com.dwurdy.sharks.entity.OceanAnimal;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** A shark that has its victim in sight puts on speed until it is out of reach again. */
public final class Sprint {
   private static final int INTERVAL_TICKS = 10;

   private Sprint() {
   }

   /** Sprints while the target is at most {@code range} blocks away. */
   public static <T extends Mob & OceanAnimal> void towardsTarget(T shark, double range) {
      if (Nearby.isTurnOf(shark, INTERVAL_TICKS)) {
         LivingEntity target = shark.getTarget();
         run(shark, target != null && target.isAlive() && shark.distanceToSqr(target) <= range * range, 0);
      }
   }

   /** Call every ten ticks: the frenzy lasts just long enough to reach the next call. */
   public static <T extends Mob & OceanAnimal> void run(T shark, boolean wanted, int amplifier) {
      if (wanted && shark.isInWaterOrBubble()) {
         shark.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY.get(), INTERVAL_TICKS + 5, amplifier, false, false));
         shark.setAnimation("sprint");
      } else if (!Bolt.isRunning(shark)) {
         shark.setAnimation(AnimalVisuals.REST);
      }
   }
}
