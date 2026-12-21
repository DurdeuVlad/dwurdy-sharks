package net.mcreator.sharks.potion;

import net.mcreator.sharks.procedures.ParasiteEffectStartedappliedProcedure;
import net.mcreator.sharks.procedures.ParasiteOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class ParasiteMobEffect extends MobEffect {
   public ParasiteMobEffect() {
      super(MobEffectCategory.HARMFUL, -10340296);
   }

   // 1.21.1 MobEffect#onEffectStarted does not exist on 1.20.1; addAttributeModifiers is the hook
   // LivingEntity#onEffectAdded calls (server side) when the effect is applied, as MCreator 1.20.1 uses.
   @Override
   public void addAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      ParasiteEffectStartedappliedProcedure.execute(entity.level(), entity);
      super.addAttributeModifiers(entity, attributeMap, amplifier);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      ParasiteOnEffectActiveTickProcedure.execute(entity.level(), entity);
      super.applyEffectTick(entity, amplifier);
   }
}
