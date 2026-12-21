package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class MegalodonRightClickedOnEntityProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (SharkFeedingProcedure.feed(entity, sourceentity, DwurdySharksModItems.FISH_BUCKET.get(), SharkFeedingProcedure.COOLDOWN_TICKS, null,
         (shark, player) -> {
            player.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.JAWS.get(), 6000, 0));
            player.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY.get(), 6000, 2));
            shark.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, true, false));
         }, "entity.ravager.attack")) {
         return;
      }
      SharkFeedingProcedure.feed(entity, sourceentity, DwurdySharksModItems.EGG_CAPSULE.get(), SharkFeedingProcedure.COOLDOWN_TICKS, "dwurdysharks:land_shark_achievement",
         (shark, player) -> {
            shark.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FERTILIZED.get(), 13000, 0, true, false));
         }, "entity.ravager.attack", "entity.zombie_villager.cure");
   }
}
