package com.dwurdy.sharks.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;

/**
 * Faster swimming and steadier footing per level. These are attribute modifiers, so the game removes
 * them with the effect and never touches the base values that are written to the save.
 */
public class FrenzyEffect extends MobEffect {
   private static final String SWIM_SPEED_MODIFIER_ID = "5d0e6c1a-7b0c-4f0b-9a43-0f7c5b1de201";
   private static final String KNOCKBACK_MODIFIER_ID = "5d0e6c1a-7b0c-4f0b-9a43-0f7c5b1de202";
   private static final double SWIM_SPEED_PER_LEVEL = 1.25;
   private static final double KNOCKBACK_RESISTANCE_PER_LEVEL = 0.35;
   private static final int PARTICLE_INTERVAL_TICKS = 5;

   public FrenzyEffect() {
      super(MobEffectCategory.BENEFICIAL, 0xFFFF0000);
      this.addAttributeModifier(ForgeMod.SWIM_SPEED.get(), SWIM_SPEED_MODIFIER_ID, SWIM_SPEED_PER_LEVEL, AttributeModifier.Operation.ADDITION);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_MODIFIER_ID, KNOCKBACK_RESISTANCE_PER_LEVEL, AttributeModifier.Operation.ADDITION);
   }

   @Override
   public boolean isDurationEffectTick(int duration, int amplifier) {
      return duration % PARTICLE_INTERVAL_TICKS == 0;
   }

   @Override
   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity.level() instanceof ServerLevel level) {
         level.sendParticles(ParticleTypes.DOLPHIN, entity.getX(), entity.getY(), entity.getZ(), 5, 0.15, 0.0, 0.15, 2.0);
      }
   }
}
