package net.mcreator.sharks.effect;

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
   public void onEffectStarted(LivingEntity entity, int amplifier) {
      Parasites.play(entity, SoundEvents.BEEHIVE_ENTER);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return duration % 10 == 0;
   }

   @Override
   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      Parasites.suck(entity);
      return true;
   }

   @Override
   public void onEnd(LivingEntity entity) {
      Parasites.dropOff(entity);
   }
}
