package net.mcreator.sharks.effect;

import net.mcreator.sharks.init.DwurdySharksModMobEffects;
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
   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide()) {
         entity.removeEffect(DwurdySharksModMobEffects.PARASITE);
      }
      return true;
   }
}
