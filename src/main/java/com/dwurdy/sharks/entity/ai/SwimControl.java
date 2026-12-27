package com.dwurdy.sharks.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

/** Steers an animal through water in all three dimensions. On land it can only drag itself along. */
public class SwimControl extends MoveControl {
   private static final double BUOYANCY = 0.005;
   private static final double RADIANS_TO_DEGREES = 180.0 / Math.PI;
   private static final float MAX_TURN = 10.0F;
   private static final float MAX_PITCH = 85.0F;
   private static final float MAX_PITCH_CHANGE = 5.0F;
   private static final float LAND_SPEED_FACTOR = 0.05F;

   public SwimControl(Mob mob) {
      super(mob);
   }

   @Override
   public void tick() {
      if (this.mob.isInWater()) {
         this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(0.0, BUOYANCY, 0.0));
      }

      if (this.operation != Operation.MOVE_TO || this.mob.getNavigation().isDone()) {
         this.mob.setSpeed(0.0F);
         this.mob.setYya(0.0F);
         this.mob.setZza(0.0F);
         return;
      }

      double dx = this.wantedX - this.mob.getX();
      double dy = this.wantedY - this.mob.getY();
      double dz = this.wantedZ - this.mob.getZ();
      double baseSpeed = this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
      float speed = (float)(this.speedModifier * baseSpeed);
      float yaw = (float)(Mth.atan2(dz, dx) * RADIANS_TO_DEGREES) - 90.0F;
      this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, MAX_TURN));
      this.mob.yBodyRot = this.mob.getYRot();
      this.mob.yHeadRot = this.mob.getYRot();
      if (!this.mob.isInWater()) {
         this.moveOnLand(speed, dx, dy, dz);
         return;
      }

      this.mob.setSpeed((float)baseSpeed);
      float pitch = -((float)(Mth.atan2(dy, (float)Math.sqrt(dx * dx + dz * dz)) * RADIANS_TO_DEGREES));
      pitch = Mth.clamp(Mth.wrapDegrees(pitch), -MAX_PITCH, MAX_PITCH);
      // Not rotlerp: it answers 342 for -18 degrees, and setXRot makes that 90, which is straight down.
      this.mob.setXRot(this.rotateTowards(this.mob.getXRot(), pitch, MAX_PITCH_CHANGE));
      this.mob.setZza(Mth.cos(this.mob.getXRot() * Mth.DEG_TO_RAD) * speed);
      this.mob.setYya((float)(speed * dy));
   }

   /** Out of the water: the way to the next point of the path, which the animal already faces. */
   protected void moveOnLand(float speed, double dx, double dy, double dz) {
      this.mob.setSpeed(speed * LAND_SPEED_FACTOR);
   }
}
