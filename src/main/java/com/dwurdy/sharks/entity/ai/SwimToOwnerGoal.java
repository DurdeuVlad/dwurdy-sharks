package com.dwurdy.sharks.entity.ai;

import java.util.EnumSet;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;

/** Keeps a tamed swimmer near its owner. Minecraft's own goal refuses animals that can only swim. */
public class SwimToOwnerGoal extends Goal {
   private static final int INTERVAL_TICKS = 10;
   private static final double CLOSE_ENOUGH = 2.0;
   private final TamableAnimal animal;
   private final double speed;
   private final double startDistance;
   private final double giveUpDistance;
   private int ticksToNextPath;

   public SwimToOwnerGoal(TamableAnimal animal, double speed, double startDistance, double giveUpDistance) {
      this.animal = animal;
      this.speed = speed;
      this.startDistance = startDistance;
      this.giveUpDistance = giveUpDistance;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   private boolean mayFollow(double minDistance) {
      LivingEntity owner = this.animal.getOwner();
      return owner != null && owner.isAlive() && !owner.isSpectator() && !this.animal.isOrderedToSit()
         && !this.animal.closerThan(owner, minDistance) && this.animal.closerThan(owner, this.giveUpDistance);
   }

   @Override
   public boolean canUse() {
      return this.mayFollow(this.startDistance);
   }

   @Override
   public boolean canContinueToUse() {
      return this.mayFollow(CLOSE_ENOUGH);
   }

   @Override
   public void start() {
      this.ticksToNextPath = 0;
   }

   @Override
   public void stop() {
      this.animal.getNavigation().stop();
   }

   @Override
   public void tick() {
      LivingEntity owner = this.animal.getOwner();
      if (owner == null) {
         return;
      }
      this.animal.getLookControl().setLookAt(owner, 10.0F, this.animal.getMaxHeadXRot());
      if (--this.ticksToNextPath <= 0) {
         this.ticksToNextPath = this.adjustedTickDelay(INTERVAL_TICKS);
         this.animal.getNavigation().moveTo(owner, this.speed);
      }
   }
}
