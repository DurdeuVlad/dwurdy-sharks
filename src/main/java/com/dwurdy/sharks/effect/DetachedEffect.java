package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Marks someone who has just lost a parasite, so that no second shark drops off. Players never see it. */
public class DetachedEffect extends HiddenEffect {
   public DetachedEffect() {
      super(MobEffectCategory.BENEFICIAL, 0xFFFF0000);
   }

   @Override
   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   @Override
   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide()) {
         entity.removeEffect(DwurdySharksModMobEffects.PARASITE.get());
      }
   }
}
