package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.entity.BullSharkEntity;
import com.dwurdy.sharks.entity.MegalodonEntity;
import com.dwurdy.sharks.entity.WhitetipSharkEntity;
import com.dwurdy.sharks.entity.behavior.Aggro;
import com.dwurdy.sharks.entity.behavior.Nearby;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/** Smells of prey: the fiercest sharks close by turn on the bearer. Players never see it. */
public class PreyEffect extends MobEffect {
   public PreyEffect() {
      super(MobEffectCategory.HARMFUL, 0xFFFF0000);
   }

   private static final double SMELL_SIDE = 4.0;

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return true;
   }

   @Override
   public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
      if (!(entity instanceof Player player && player.getAbilities().instabuild)) {
         for (Mob shark : level.getEntitiesOfClass(Mob.class, Nearby.cube(entity, SMELL_SIDE), PreyEffect::isFierce)) {
            Aggro.considerTarget(shark, entity);
         }
      }
      return true;
   }

   private static boolean isFierce(Mob mob) {
      return mob instanceof BullSharkEntity || mob instanceof MegalodonEntity || mob instanceof WhitetipSharkEntity;
   }
}
