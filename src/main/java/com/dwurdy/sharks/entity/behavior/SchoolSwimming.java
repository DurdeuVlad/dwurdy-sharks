package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.entity.AnimalVisuals;
import com.dwurdy.sharks.entity.OceanAnimal;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * Swimming in a school, after Craig Reynolds' boids: every fish stays close to the others, swims the way they swim and
 * keeps a little distance. Anything big that comes near scatters them.
 */
public final class SchoolSwimming {
   private static final int LOOK_INTERVAL_TICKS = 4;
   private static final double SIGHT = 16.0;
   private static final double THREAT_DISTANCE = 4.0;
   private static final double PANIC_DISTANCE = 1.0;
   private static final double ELBOW_ROOM = 1.5;
   private static final double COHESION = 1.5;
   private static final double ALIGNMENT = 2.0;
   private static final double SEPARATION = 3.5;
   private static final double DEEP_WATER = 8.0;
   private static final double PULL_TO_SURFACE_WHEN_DEEP = 5.0;
   private static final double PULL_TO_SURFACE = 0.1;
   private static final double CALM_TURN = 0.1;
   private static final double HASTY_TURN = 0.5;
   private static final double FLATTEN = 0.2;
   private static final double PANIC_SPEED = 1.5;
   private static final double MIN_SPEED = 0.1;
   private final PathfinderMob fish;
   private Vec3 heading = Vec3.ZERO;
   private double turn = CALM_TURN;
   private boolean panicking;

   public <T extends PathfinderMob & OceanAnimal> SchoolSwimming(T fish) {
      this.fish = fish;
   }

   public void tick() {
      if (!this.fish.isInWater()) {
         this.heading = Vec3.ZERO;
         this.setPanicking(false);
         return;
      }
      if (this.heading == Vec3.ZERO || Nearby.isTurnOf(this.fish, LOOK_INTERVAL_TICKS)) {
         this.lookAround();
      }
      double speed = Math.max(MIN_SPEED, this.fish.getAttributeValue(Attributes.MOVEMENT_SPEED)) * (this.panicking ? PANIC_SPEED : 1.0);
      Vec3 motion = this.fish.getDeltaMovement().lerp(this.heading.scale(speed), this.turn);
      this.fish.setDeltaMovement(motion);
      if (motion.lengthSqr() > 0.001) {
         float yaw = (float)(Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90.0F;
         this.fish.setYRot(yaw);
         this.fish.setYHeadRot(yaw);
         this.fish.setYBodyRot(yaw);
         this.fish.setXRot((float)(-Mth.atan2(motion.y, motion.horizontalDistance()) * Mth.RAD_TO_DEG));
      }
   }

   private void lookAround() {
      Vec3 here = this.fish.position();
      Vec3 fleeing = Vec3.ZERO;
      Vec3 centre = Vec3.ZERO;
      Vec3 common = Vec3.ZERO;
      Vec3 apart = Vec3.ZERO;
      int others = 0;
      boolean panic = false;
      for (LivingEntity other : this.fish.level().getEntitiesOfClass(LivingEntity.class, this.fish.getBoundingBox().inflate(SIGHT), other -> other != this.fish)) {
         double distance = Math.sqrt(other.distanceToSqr(here));
         Vec3 away = here.subtract(other.position()).normalize();
         if (other.getType() == this.fish.getType()) {
            others++;
            centre = centre.add(other.position());
            common = common.add(other.getDeltaMovement());
            if (distance < ELBOW_ROOM) {
               apart = apart.add(away.scale(1.0 / (distance + 0.01)));
            }
         } else if (distance < THREAT_DISTANCE && isThreat(other)) {
            fleeing = fleeing.add(away.scale(2.0 / (distance + 0.1)));
            panic |= distance < PANIC_DISTANCE;
         }
      }

      boolean deep = this.isWater(DEEP_WATER);
      double up = deep ? PULL_TO_SURFACE_WHEN_DEEP : this.isWater(1.5) ? PULL_TO_SURFACE : 0.0;
      boolean threatened = fleeing.lengthSqr() > 0.0;
      Vec3 wanted;
      if (threatened) {
         wanted = this.fish.horizontalCollision ? fleeing.normalize().add(0.0, 0.8, 0.0) : fleeing;
      } else {
         if (others > 0) {
            wanted = centre.scale(1.0 / others).subtract(here).normalize().scale(COHESION).add(common.normalize().scale(ALIGNMENT))
               .add(apart.scale(SEPARATION)).add(0.0, up, 0.0);
         } else {
            wanted = this.fish.getDeltaMovement().horizontalDistanceSqr() < 0.001 || this.fish.horizontalCollision
               ? this.anyDirection() : this.fish.getDeltaMovement().normalize().add(0.0, up * 0.5, 0.0);
         }
         wanted = wanted.normalize();
         if (!deep) {
            wanted = new Vec3(wanted.x, wanted.y * FLATTEN, wanted.z);
         }
      }
      this.heading = wanted.lengthSqr() > 1.0E-6 ? wanted.normalize() : this.anyDirection();
      this.turn = threatened || deep ? HASTY_TURN : CALM_TURN;
      this.setPanicking(panic);
   }

   private Vec3 anyDirection() {
      double angle = this.fish.getRandom().nextDouble() * Mth.TWO_PI;
      return new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
   }

   private boolean isWater(double above) {
      return this.fish.level().getFluidState(BlockPos.containing(this.fish.getX(), this.fish.getY() + above, this.fish.getZ())).is(FluidTags.WATER);
   }

   private static boolean isThreat(LivingEntity other) {
      return EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(other) && !other.getType().is(DwurdySharksEntityTypeTags.SARDINES_IGNORE);
   }

   private void setPanicking(boolean panicking) {
      if (panicking) {
         this.fish.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY.get(), 20, 0, false, false));
      }
      if (panicking != this.panicking) {
         this.panicking = panicking;
         ((OceanAnimal)this.fish).setAnimation(panicking ? "sprint" : AnimalVisuals.REST);
      }
   }
}
