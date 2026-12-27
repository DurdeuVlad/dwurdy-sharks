package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.init.DwurdySharksModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** A land shark is about to be born. Milk does not help. Players never see it. */
public class FertilizedEffect extends MobEffect implements HasEnding {
   public FertilizedEffect() {
      super(MobEffectCategory.NEUTRAL, 0xFF9656A2);
   }

   @Override
   public void onEnd(LivingEntity entity) {
      if (entity.level() instanceof ServerLevel level) {
         Entity shark = DwurdySharksModEntities.LAND_SHARK.get().spawn(level, entity.blockPosition(), EntitySpawnReason.MOB_SUMMONED);
         if (shark != null) {
            shark.setDeltaMovement(Vec3.ZERO);
         }
         Parasites.play(entity, SoundEvents.BEEHIVE_EXIT);
      }
   }
}
