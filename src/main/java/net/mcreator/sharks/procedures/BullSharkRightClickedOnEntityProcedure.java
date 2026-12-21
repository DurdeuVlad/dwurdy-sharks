package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class BullSharkRightClickedOnEntityProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      SharkFeedingProcedure.feed(entity, sourceentity, DwurdySharksModItems.FISH_BUCKET.get(), SharkFeedingProcedure.COOLDOWN_TICKS, "dwurdysharks:shark_aid",
         (shark, player) -> {
            player.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.JAWS.get(), 3000, 0));
            shark.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, true, false));
         }, "entity.panda.bite");
   }
}
