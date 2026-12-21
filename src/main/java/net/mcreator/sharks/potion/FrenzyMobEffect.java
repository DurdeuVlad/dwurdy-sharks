package net.mcreator.sharks.potion;

import net.mcreator.sharks.procedures.FrenzyEffectStartedappliedProcedure;
import net.mcreator.sharks.procedures.FrenzyOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class FrenzyMobEffect extends MobEffect {
   public FrenzyMobEffect() {
      super(MobEffectCategory.BENEFICIAL, -65536);
   }

   // 1.21.1 MobEffect#onEffectStarted does not exist on 1.20.1; addAttributeModifiers is the hook
   // LivingEntity#onEffectAdded calls (server side) when the effect is applied, as MCreator 1.20.1 uses.
   @Override
   public void addAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      FrenzyEffectStartedappliedProcedure.execute(entity.level(), entity);
      super.addAttributeModifiers(entity, attributeMap, amplifier);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      FrenzyOnEffectActiveTickProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ());
      super.applyEffectTick(entity, amplifier);
   }
}
