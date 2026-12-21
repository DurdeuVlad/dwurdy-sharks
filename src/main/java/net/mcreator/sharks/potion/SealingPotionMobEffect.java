package net.mcreator.sharks.potion;

import net.mcreator.sharks.procedures.SealingPotionOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class SealingPotionMobEffect extends MobEffect {
   public SealingPotionMobEffect() {
      super(MobEffectCategory.BENEFICIAL, -3230104);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      SealingPotionOnEffectActiveTickProcedure.execute(entity);
      super.applyEffectTick(entity, amplifier);
   }
}
