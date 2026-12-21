package net.mcreator.sharks.procedures;

import net.mcreator.sharks.entity.LandSharkEntity;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;

public final class LandSharkOnEntityTickUpdateProcedure {
   private static final int CHECK_INTERVAL_TICKS = 10;

   private LandSharkOnEntityTickUpdateProcedure() {
   }

   public static void execute(Entity entity) {
      if (!(entity instanceof LandSharkEntity shark) || shark.level().isClientSide()
         || (shark.tickCount + shark.getId()) % CHECK_INTERVAL_TICKS != 0) {
         return;
      }
      // "Sitting" is stored inverted: it is true while the shark is free to move. The pose flag is not saved, so restore it here.
      shark.setShiftKeyDown(shark.isTame() && !shark.getPersistentData().getBoolean("Sitting"));
      if (shark.isInWaterOrBubble()) {
         shark.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY.get(), 20, 3, true, false));
         shark.setAnimation("swim");
      } else {
         shark.setAnimation("empty");
      }
   }
}
