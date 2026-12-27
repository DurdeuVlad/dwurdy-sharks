package com.dwurdy.sharks.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** A shark out of the water. It ends as soon as the animal is wet. Players never see it. */
public class DryoutEffect extends MobEffect {
   public DryoutEffect() {
      super(MobEffectCategory.HARMFUL, 0xFF9A9692);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return true;
   }

   @Override
   public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
      if (entity.isInWaterOrRain()) {
         return false;
      }
      entity.hurt(entity.damageSources().dryOut(), 1.0F);
      return true;
   }
}
