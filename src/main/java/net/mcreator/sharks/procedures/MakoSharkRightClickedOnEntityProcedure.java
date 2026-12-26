package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class MakoSharkRightClickedOnEntityProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      SharkFeedingProcedure.feed(entity, sourceentity, DwurdySharksModItems.FISH_BUCKET.get(), DwurdySharksConfig.FEEDING_COOLDOWN_SECONDS, null,
         (shark, player) -> {
            SharkFeedingProcedure.bonus(player, DwurdySharksModMobEffects.FRENZY.get(), 6000, 2);
            shark.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, true, false));
         }, "entity.fox.bite");
   }
}
