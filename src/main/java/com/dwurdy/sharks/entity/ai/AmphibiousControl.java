package com.dwurdy.sharks.entity.ai;

import net.minecraft.world.entity.Mob;

/** Swims like {@link SwimControl}, but also walks: at a share of the swimming speed, and it can jump up a block. */
public class AmphibiousControl extends SwimControl {
   private final float landSpeedFactor;

   public AmphibiousControl(Mob mob, float landSpeedFactor) {
      super(mob);
      this.landSpeedFactor = landSpeedFactor;
   }

   @Override
   protected void moveOnLand(float speed, double dx, double dy, double dz) {
      this.mob.setSpeed(speed * this.landSpeedFactor);
      if (this.mob.horizontalCollision && this.mob.onGround() && dy > this.mob.maxUpStep()) {
         this.mob.getJumpControl().jump();
      }
   }
}
