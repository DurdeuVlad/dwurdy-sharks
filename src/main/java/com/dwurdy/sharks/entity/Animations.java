package com.dwurdy.sharks.entity;

import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.AnimationTest;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/** The looping animations the models have in common, built once instead of once per frame. */
final class Animations {
   static final RawAnimation FLOP = loop("flop");
   static final RawAnimation IDLE = loop("idle");
   static final RawAnimation LAND = loop("land");
   static final RawAnimation SPRINT = loop("sprint");
   static final RawAnimation SWIM = loop("swim");
   static final RawAnimation WALK = loop("walk");

   private Animations() {
   }

   static RawAnimation loop(String name) {
      return RawAnimation.begin().thenLoop(name);
   }

   static boolean isMoving(AnimationTest<?> state) {
      return state.isMoving();
   }

   /** The usual shark: {@code swimming} in water, lying on its side out of it. */
   static RawAnimation swimOrLieOnLand(Entity animal, RawAnimation swimming, RawAnimation sprintingOnLand) {
      if (animal.isInWater()) {
         return swimming;
      }
      return animal.isSprinting() ? sprintingOnLand : LAND;
   }

   /** For models whose idle animation only plays while they hold still. */
   static RawAnimation swimOrIdle(Entity animal, AnimationTest<?> state, RawAnimation swimming) {
      if (isMoving(state) && !animal.isSprinting()) {
         return swimming;
      }
      return swimOrLieOnLand(animal, IDLE, SPRINT);
   }

   /** Krill and pilot fish: they only idle in the water. */
   static RawAnimation swimOrIdleSmall(Entity animal, AnimationTest<?> state) {
      if (isMoving(state)) {
         return SWIM;
      }
      return animal.isInWater() ? IDLE : LAND;
   }

   /** Remoras and cookiecutter sharks out of the water: still while carried along, thrashing when angry, else {@code onLand}. */
   static RawAnimation latchedOrOnLand(Mob animal, AnimationTest<?> state, RawAnimation onLand) {
      if (animal.isSprinting()) {
         return SWIM;
      }
      if (state.isMoving() && animal.isVehicle()) {
         return IDLE;
      }
      return state.isMoving() && animal.isAggressive() ? SWIM : onLand;
   }
}
