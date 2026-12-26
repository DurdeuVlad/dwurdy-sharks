package net.mcreator.sharks.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForgeMod;

/**
 * Faster swimming and steadier footing per level. These are attribute modifiers, so the game removes
 * them with the effect and never touches the base values that are written to the save.
 */
public class FrenzyEffect extends MobEffect {
   private static final ResourceLocation MODIFIER_ID = ResourceLocation.fromNamespaceAndPath("dwurdysharks", "effect.frenzy");
   private static final double SWIM_SPEED_PER_LEVEL = 1.25;
   private static final double KNOCKBACK_RESISTANCE_PER_LEVEL = 0.35;
   private static final int PARTICLE_INTERVAL_TICKS = 5;

   public FrenzyEffect() {
      super(MobEffectCategory.BENEFICIAL, 0xFFFF0000);
      this.addAttributeModifier(NeoForgeMod.SWIM_SPEED, MODIFIER_ID, SWIM_SPEED_PER_LEVEL, AttributeModifier.Operation.ADD_VALUE);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, MODIFIER_ID, KNOCKBACK_RESISTANCE_PER_LEVEL, AttributeModifier.Operation.ADD_VALUE);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return duration % PARTICLE_INTERVAL_TICKS == 0;
   }

   @Override
   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity.level() instanceof ServerLevel level) {
         level.sendParticles(ParticleTypes.DOLPHIN, entity.getX(), entity.getY(), entity.getZ(), 5, 0.15, 0.0, 0.15, 2.0);
      }
      return true;
   }
}
