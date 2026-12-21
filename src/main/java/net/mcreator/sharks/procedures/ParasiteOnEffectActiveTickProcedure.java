package net.mcreator.sharks.procedures;

import net.mcreator.sharks.entity.CookiecutterSharkEntity;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class ParasiteOnEffectActiveTickProcedure {
   private ParasiteOnEffectActiveTickProcedure() {
   }

   public static void execute(LivingEntity entity) {
      if (entity.level() instanceof ServerLevel level
         && !(entity instanceof CookiecutterSharkEntity)
         && !(entity instanceof Player player && player.getAbilities().instabuild)
         && !entity.hasEffect(DwurdySharksModMobEffects.SEALING.get())) {
         entity.hurt(BleedingOnEffectActiveTickProcedure.bleedingDamage(level), 0.125F);
      }
   }
}
