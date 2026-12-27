package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;

/** Out of the water small sharks flop about like fish. The big ones only start once they have been dry for a while. */
public final class Flopping {
   private static final int PATIENCE_TICKS = 300;

   private Flopping() {
   }

   public static void tick(Mob animal) {
      if (!animal.onGround() || animal.isInWaterOrBubble() || animal.isPassenger() || !animal.isAlive() || animal.isNoAi()
         || !isRestless(animal) || !DwurdySharksConfig.SHARKS_FLOP_ON_LAND.get()) {
         return;
      }
      RandomSource random = animal.getRandom();
      animal.setDeltaMovement(animal.getDeltaMovement().add((random.nextFloat() - 0.5F) * 0.2F, 0.4, (random.nextFloat() - 0.5F) * 0.2F));
      animal.setYRot(random.nextFloat() * 360.0F);
      animal.setOnGround(false);
      animal.hasImpulse = true;
      animal.playSound(SoundEvents.SALMON_FLOP, 1.0F, animal.getVoicePitch());
   }

   private static boolean isRestless(Mob animal) {
      return animal.getType().is(DwurdySharksEntityTypeTags.FLOPS_LIKE_A_FISH)
         || animal.getType().is(DwurdySharksEntityTypeTags.FLOPS_WHEN_DRY)
            && (Dryout.dryTicks(animal) >= PATIENCE_TICKS || animal.hasEffect(DwurdySharksModMobEffects.FRENZY.get()));
   }
}
