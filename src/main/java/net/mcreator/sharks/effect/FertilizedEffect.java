package net.mcreator.sharks.effect;

import java.util.Set;
import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.EffectCure;

/** A land shark is about to be born. Milk does not help. Players never see it. */
public class FertilizedEffect extends MobEffect implements HasEnding {
   public FertilizedEffect() {
      super(MobEffectCategory.NEUTRAL, 0xFF9656A2);
   }

   @Override
   public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance instance) {
   }

   @Override
   public void onEnd(LivingEntity entity) {
      if (entity.level() instanceof ServerLevel level) {
         Entity shark = DwurdySharksModEntities.LAND_SHARK.get().spawn(level, entity.blockPosition(), MobSpawnType.MOB_SUMMONED);
         if (shark != null) {
            shark.setDeltaMovement(Vec3.ZERO);
         }
         Parasites.play(entity, SoundEvents.BEEHIVE_EXIT);
      }
   }
}
