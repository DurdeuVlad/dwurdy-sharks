package net.mcreator.sharks.potion;

import net.mcreator.sharks.procedures.BleedingOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class BleedingMobEffect extends MobEffect {
   public BleedingMobEffect() {
      super(MobEffectCategory.HARMFUL, -10092544);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return duration % 10 == 0;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      BleedingOnEffectActiveTickProcedure.execute(entity);
      super.applyEffectTick(entity, amplifier);
   }
}
