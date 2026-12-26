package net.mcreator.sharks.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/** Chases the target and bites it. The reach follows the width of both bodies, or is fixed for a few species. */
public class BiteGoal extends MeleeAttackGoal {
   private static final double BY_BODY_SIZE = -1.0;
   private final double fixedReachSqr;

   public BiteGoal(PathfinderMob mob, double speed) {
      this(mob, speed, BY_BODY_SIZE);
   }

   public BiteGoal(PathfinderMob mob, double speed, double fixedReachSqr) {
      super(mob, speed, false);
      this.fixedReachSqr = fixedReachSqr;
   }

   @Override
   protected boolean canPerformAttack(LivingEntity target) {
      return this.isTimeToAttack() && this.mob.distanceToSqr(target) < this.reachSqr(target) && this.mob.getSensing().hasLineOfSight(target);
   }

   private double reachSqr(LivingEntity target) {
      return this.fixedReachSqr == BY_BODY_SIZE ? this.mob.getBbWidth() * this.mob.getBbWidth() + target.getBbWidth() : this.fixedReachSqr;
   }
}
