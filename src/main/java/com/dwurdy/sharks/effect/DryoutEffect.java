package com.dwurdy.sharks.effect;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** A shark out of the water. It ends as soon as the animal is wet. Players never see it. */
public class DryoutEffect extends HiddenEffect {
   public DryoutEffect() {
      super(MobEffectCategory.HARMFUL, 0xFF9A9692);
   }

   @Override
   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   @Override
   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity.isInWaterRainOrBubble()) {
         entity.removeEffect(this);
      } else {
         entity.hurt(entity.damageSources().dryOut(), 1.0F);
      }
   }
}
