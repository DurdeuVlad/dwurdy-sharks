package net.mcreator.sharks.potion;

import net.minecraft.server.level.ServerLevel;
import net.mcreator.sharks.procedures.FrenzyOnEffectActiveTickProcedure;
import net.minecraft.resources.Identifier;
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
public class FrenzyMobEffect extends MobEffect {
   private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath("dwurdysharks", "effect.frenzy");
   private static final double SWIM_SPEED_PER_LEVEL = 1.25;
   private static final double KNOCKBACK_RESISTANCE_PER_LEVEL = 0.35;
   private static final int PARTICLE_INTERVAL_TICKS = 5;

   public FrenzyMobEffect() {
      super(MobEffectCategory.BENEFICIAL, -65536);
      this.addAttributeModifier(NeoForgeMod.SWIM_SPEED, MODIFIER_ID, SWIM_SPEED_PER_LEVEL, AttributeModifier.Operation.ADD_VALUE);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, MODIFIER_ID, KNOCKBACK_RESISTANCE_PER_LEVEL, AttributeModifier.Operation.ADD_VALUE);
   }

   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return duration % PARTICLE_INTERVAL_TICKS == 0;
   }

   public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
      FrenzyOnEffectActiveTickProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ());
      return super.applyEffectTick(level, entity, amplifier);
   }
}
