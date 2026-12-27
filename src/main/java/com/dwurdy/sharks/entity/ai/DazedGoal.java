package com.dwurdy.sharks.entity.ai;

import com.dwurdy.sharks.entity.GreaterAxodileEntity;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** After a crash the greater axodile lies still. It only snaps at a target that comes too close. */
public class DazedGoal extends Goal {
   private static final double SNAP_REACH = 2.45;
   private static final int SNAP_INTERVAL_TICKS = 20;
   private final GreaterAxodileEntity axodile;
   private int nextSnap;

   public DazedGoal(GreaterAxodileEntity axodile) {
      this.axodile = axodile;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
   }

   @Override
   public boolean canUse() {
      return this.axodile.isDazed();
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   @Override
   public void start() {
      this.axodile.getNavigation().stop();
      this.nextSnap = 0;
   }

   @Override
   public void tick() {
      this.nextSnap--;
      LivingEntity target = this.axodile.getTarget();
      if (target == null || !(this.axodile.level() instanceof ServerLevel level)) {
         return;
      }
      this.axodile.getLookControl().setLookAt(target, 30.0F, 30.0F);
      if (this.nextSnap <= 0 && this.axodile.closerThan(target, SNAP_REACH)) {
         this.axodile.swing(InteractionHand.MAIN_HAND);
         this.axodile.doHurtTarget(level, target);
         this.nextSnap = SNAP_INTERVAL_TICKS;
      }
   }
}
