package com.dwurdy.sharks.entity.ai;

import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksModGameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

/** Hunts players while the aggressive sharks game rule is on and the settings don't exempt the species. */
public class HuntPlayersGoal extends NearestAttackableTargetGoal<Player> {
   public HuntPlayersGoal(Mob mob) {
      super(mob, Player.class, true, true);
   }

   public HuntPlayersGoal(Mob mob, TargetingConditions.Selector victims) {
      super(mob, Player.class, 10, true, true, victims);
   }

   @Override
   public boolean canUse() {
      return super.canUse() && mayHuntPlayers(this.mob);
   }

   @Override
   public boolean canContinueToUse() {
      return super.canContinueToUse() && mayHuntPlayers(this.mob);
   }

   public static boolean mayHuntPlayers(Mob mob) {
      return mob.level() instanceof ServerLevel level && level.getGameRules().get(DwurdySharksModGameRules.AGGRESSIVE_SHARKS.get())
         && DwurdySharksConfig.huntsPlayers(mob.getType());
   }
}
