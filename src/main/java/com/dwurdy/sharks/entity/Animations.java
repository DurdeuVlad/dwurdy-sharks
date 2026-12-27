package com.dwurdy.sharks.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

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

   static boolean isMoving(AnimationState<?> state) {
      return state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= 0.15F;
   }

   /** The usual shark: {@code swimming} in water, lying on its side out of it. */
   static RawAnimation swimOrLieOnLand(Entity animal, RawAnimation swimming, RawAnimation sprintingOnLand) {
      if (animal.isInWaterOrBubble()) {
         return swimming;
      }
      return animal.isSprinting() ? sprintingOnLand : LAND;
   }

   /** For models whose idle animation only plays while they hold still. */
   static RawAnimation swimOrIdle(Entity animal, AnimationState<?> state, RawAnimation swimming) {
      if (isMoving(state) && !animal.isSprinting()) {
         return swimming;
      }
      return swimOrLieOnLand(animal, IDLE, SPRINT);
   }

   /** Krill and pilot fish: they only idle in the water. */
   static RawAnimation swimOrIdleSmall(Entity animal, AnimationState<?> state) {
      if (isMoving(state)) {
         return SWIM;
      }
      return animal.isInWaterOrBubble() ? IDLE : LAND;
   }

   /** Remoras and cookiecutter sharks out of the water: still while carried along, thrashing when angry, else {@code onLand}. */
   static RawAnimation latchedOrOnLand(Mob animal, AnimationState<?> state, RawAnimation onLand) {
      if (animal.isSprinting()) {
         return SWIM;
      }
      if (state.isMoving() && animal.isVehicle()) {
         return IDLE;
      }
      return state.isMoving() && animal.isAggressive() ? SWIM : onLand;
   }
}
