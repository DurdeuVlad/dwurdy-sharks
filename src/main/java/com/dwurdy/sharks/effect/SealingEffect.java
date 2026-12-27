package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Closes wounds and keeps parasites, poison and withering away. */
public class SealingEffect extends MobEffect {
   public SealingEffect() {
      super(MobEffectCategory.BENEFICIAL, 0xFFCEB668);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return true;
   }

   @Override
   public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
      entity.removeEffect(DwurdySharksModMobEffects.BLEEDING);
      entity.removeEffect(DwurdySharksModMobEffects.PARASITE);
      entity.removeEffect(MobEffects.WITHER);
      entity.removeEffect(MobEffects.POISON);
      return true;
   }
}
