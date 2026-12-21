package net.mcreator.sharks.potion;

import net.mcreator.sharks.procedures.FrenzyOnEffectActiveTickProcedure;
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
public class FrenzyMobEffect extends MobEffect {
   private static final String SWIM_SPEED_MODIFIER_ID = "5d0e6c1a-7b0c-4f0b-9a43-0f7c5b1de201";
   private static final String KNOCKBACK_MODIFIER_ID = "5d0e6c1a-7b0c-4f0b-9a43-0f7c5b1de202";
   private static final double SWIM_SPEED_PER_LEVEL = 1.25;
   private static final double KNOCKBACK_RESISTANCE_PER_LEVEL = 0.35;
   private static final int PARTICLE_INTERVAL_TICKS = 5;

   public FrenzyMobEffect() {
      super(MobEffectCategory.BENEFICIAL, -65536);
      this.addAttributeModifier(ForgeMod.SWIM_SPEED.get(), SWIM_SPEED_MODIFIER_ID, SWIM_SPEED_PER_LEVEL, AttributeModifier.Operation.ADDITION);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_MODIFIER_ID, KNOCKBACK_RESISTANCE_PER_LEVEL, AttributeModifier.Operation.ADDITION);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return duration % PARTICLE_INTERVAL_TICKS == 0;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      FrenzyOnEffectActiveTickProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ());
      super.applyEffectTick(entity, amplifier);
   }
}
