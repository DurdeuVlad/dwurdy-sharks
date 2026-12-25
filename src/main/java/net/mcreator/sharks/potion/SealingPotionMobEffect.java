package net.mcreator.sharks.potion;

import net.minecraft.server.level.ServerLevel;
import net.mcreator.sharks.procedures.SealingPotionOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class SealingPotionMobEffect extends MobEffect {
   public SealingPotionMobEffect() {
      super(MobEffectCategory.BENEFICIAL, -3230104);
   }

   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return true;
   }

   public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
      SealingPotionOnEffectActiveTickProcedure.execute(entity);
      return super.applyEffectTick(level, entity, amplifier);
   }
}
