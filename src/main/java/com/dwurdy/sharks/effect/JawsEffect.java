package com.dwurdy.sharks.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Never out of breath, and every hit wounds. See {@link Wounds}. */
public class JawsEffect extends MobEffect {
   public JawsEffect() {
      super(MobEffectCategory.BENEFICIAL, 0xFF8DB1C9);
   }

   @Override
   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   @Override
   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity.isSwimming() || entity.isUnderWater()) {
         entity.setAirSupply(300);
      }
   }
}
