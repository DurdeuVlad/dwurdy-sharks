package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;

public class TigerSharkRightClickedOnEntityProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      SharkFeedingProcedure.feed(entity, sourceentity, DwurdySharksModItems.FISH_BUCKET.get(), SharkFeedingProcedure.COOLDOWN_TICKS, "dwurdysharks:pleasure",
         (shark, player) -> {
            SharkFeedingProcedure.drop(shark, new ItemStack(DwurdySharksModItems.SHARK_TOOTH.get()));
            shark.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, true, false));
         }, "entity.panda.bite");
   }
}
