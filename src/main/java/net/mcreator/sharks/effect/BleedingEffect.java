package net.mcreator.sharks.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Hurts again and again, and sharks smell it. See {@link Wounds}. */
public class BleedingEffect extends MobEffect {
   public BleedingEffect() {
      super(MobEffectCategory.HARMFUL, 0xFF660000);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return duration % 10 == 0;
   }

   @Override
   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      Wounds.bleed(entity);
      return true;
   }
}
