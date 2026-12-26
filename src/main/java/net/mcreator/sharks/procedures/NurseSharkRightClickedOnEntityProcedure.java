package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class NurseSharkRightClickedOnEntityProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      SharkFeedingProcedure.feed(entity, sourceentity, DwurdySharksModItems.FISH_BUCKET.get(), DwurdySharksConfig.NURSE_SHARK_COOLDOWN_SECONDS, null,
         (shark, player) -> {
            if (DwurdySharksConfig.FEEDING_BONUS_DURATION_PERCENT.get() > 0) {
               player.addEffect(new MobEffectInstance(MobEffects.INSTANT_HEALTH, 5, 1, false, false));
            }
            shark.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, true, false));
         }, "entity.fox.bite");
   }
}
