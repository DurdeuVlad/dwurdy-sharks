package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;

public class GreenlandSharkRightClickedOnEntityProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      SharkFeedingProcedure.feed(entity, sourceentity, DwurdySharksModItems.FISH_BUCKET.get(), SharkFeedingProcedure.COOLDOWN_TICKS, null,
         (shark, player) -> {
            SharkFeedingProcedure.drop(shark, new ItemStack(Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE));
            shark.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, true, false));
         }, "entity.panda.bite");
   }
}
