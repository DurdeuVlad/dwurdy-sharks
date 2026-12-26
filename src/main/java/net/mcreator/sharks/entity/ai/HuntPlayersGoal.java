package net.mcreator.sharks.entity.ai;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModGameRules;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

/** Hunts players while the aggressive sharks game rule is on and the settings don't exempt the species. */
public class HuntPlayersGoal extends NearestAttackableTargetGoal<Player> {
   public HuntPlayersGoal(Mob mob) {
      super(mob, Player.class, true, true);
   }

   public HuntPlayersGoal(Mob mob, @Nullable Predicate<LivingEntity> victims) {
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
      return mob.level().getGameRules().getBoolean(DwurdySharksModGameRules.AGGRESSIVE_SHARKS) && DwurdySharksConfig.huntsPlayers(mob.getType());
   }
}
