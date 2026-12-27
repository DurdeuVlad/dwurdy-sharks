package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Marks someone who has just lost a parasite, so that no second shark drops off. Players never see it. */
public class DetachedEffect extends MobEffect {
   public DetachedEffect() {
      super(MobEffectCategory.BENEFICIAL, 0xFFFF0000);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return true;
   }

   @Override
   public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
      entity.removeEffect(DwurdySharksModMobEffects.PARASITE);
      return true;
   }
}
