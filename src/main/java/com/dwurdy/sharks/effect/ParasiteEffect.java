package com.dwurdy.sharks.effect;

import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** A cookiecutter shark hangs on. See {@link Parasites}. */
public class ParasiteEffect extends MobEffect implements HasEnding {
   public ParasiteEffect() {
      super(MobEffectCategory.HARMFUL, 0xFF623838);
   }

   @Override
   public void addAttributeModifiers(LivingEntity entity, AttributeMap attributes, int amplifier) {
      // The only thing Minecraft 1.20.1 calls when an effect starts.
      Parasites.play(entity, SoundEvents.BEEHIVE_ENTER);
      super.addAttributeModifiers(entity, attributes, amplifier);
   }

   @Override
   public boolean isDurationEffectTick(int duration, int amplifier) {
      return duration % 10 == 0;
   }

   @Override
   public void applyEffectTick(LivingEntity entity, int amplifier) {
      Parasites.suck(entity);
   }

   @Override
   public void onEnd(LivingEntity entity) {
      Parasites.dropOff(entity);
   }
}
