package com.dwurdy.sharks.entity.ai;

import com.dwurdy.sharks.entity.GreaterAxodileEntity;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** From deep enough water the greater axodile shoots up at a target above it. */
public class BreachGoal extends Goal {
   private static final double TARGET_HEIGHT = 1.5;
   private static final double UPWARD = 1.2;
   private static final int COOLDOWN_TICKS = 80;
   private static final int DELAY_AFTER_ROLL_TICKS = 60;
   private static final int LONGEST_TICKS = 40;
   private final GreaterAxodileEntity axodile;
   private int readyAt;
   private int startedAt;

   public BreachGoal(GreaterAxodileEntity axodile) {
      this.axodile = axodile;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
   }

   /** Rolled into the water, it needs a moment before it can leap. */
   void delayAfterRoll() {
      this.readyAt = Math.max(this.readyAt, this.axodile.tickCount + DELAY_AFTER_ROLL_TICKS);
   }

   @Override
   public boolean canUse() {
      LivingEntity target = this.axodile.getTarget();
      return target != null && target.isAlive() && this.axodile.tickCount >= this.readyAt && this.axodile.isInWater()
         && target.getY() > this.axodile.getY() + TARGET_HEIGHT
         && this.axodile.level().getFluidState(this.axodile.blockPosition().above()).is(FluidTags.WATER)
         && DwurdySharksConfig.AXODILES_LEAP.get();
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   @Override
   public void start() {
      this.startedAt = this.axodile.tickCount;
      this.readyAt = this.startedAt + COOLDOWN_TICKS;
      Vec3 way = this.axodile.getTarget().position().subtract(this.axodile.position()).normalize();
      this.axodile.getNavigation().stop();
      this.axodile.setDeltaMovement(way.x, UPWARD, way.z);
      this.axodile.hasImpulse = true;
   }

   @Override
   public boolean canContinueToUse() {
      double rising = this.axodile.getDeltaMovement().y;
      return this.axodile.tickCount - this.startedAt <= LONGEST_TICKS && !this.axodile.onGround()
         && !(this.axodile.verticalCollision) && rising > (this.axodile.isInWater() ? 0.05 : -0.5);
   }

   @Override
   public void tick() {
      Leap.faceMotion(this.axodile);
      BlockPos head = this.axodile.blockPosition().above();
      this.axodile.breakIceAround(head);
      this.axodile.breakIceAround(head.above());
   }
}
