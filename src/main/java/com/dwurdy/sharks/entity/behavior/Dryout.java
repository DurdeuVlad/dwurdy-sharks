package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/** Sharks that stay out of the water for too long dry out. The count is saved with the animal. */
public final class Dryout {
   private static final String DRY_TICKS_TAG = "dwurdysharks_dry_ticks";

   private Dryout() {
   }

   public static void tick(LivingEntity animal) {
      if (animal.isInWater()) {
         recover(animal);
      } else {
         dry(animal);
      }
   }

   /** How long the animal has been out of the water. */
   static int dryTicks(LivingEntity animal) {
      return animal.getPersistentData().getIntOr(DRY_TICKS_TAG, 0);
   }

   private static void dry(LivingEntity animal) {
      CompoundTag data = animal.getPersistentData();
      int dryTicks = data.getIntOr(DRY_TICKS_TAG, 0) + 1;
      data.putInt(DRY_TICKS_TAG, dryTicks);
      int delayTicks = DwurdySharksConfig.DRYOUT_DELAY_TICKS.get();
      if (delayTicks > 0 && dryTicks >= delayTicks && !animal.hasEffect(DwurdySharksModMobEffects.DRYOUT_EFFECT)) {
         animal.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.DRYOUT_EFFECT, DwurdySharksConfig.DRYOUT_DURATION_TICKS.get(), 0, true, false));
      }
   }

   private static void recover(LivingEntity animal) {
      animal.getPersistentData().remove(DRY_TICKS_TAG);
      if (animal.hasEffect(DwurdySharksModMobEffects.DRYOUT_EFFECT)) {
         animal.removeEffect(DwurdySharksModMobEffects.DRYOUT_EFFECT);
      }
   }
}
