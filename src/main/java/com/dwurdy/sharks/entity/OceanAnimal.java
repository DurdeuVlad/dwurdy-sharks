package com.dwurdy.sharks.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.AnimationTest;

/**
 * What all animals of this mod share, whichever vanilla class they extend. They can't share one base class: some are
 * plain mobs, some breed, some can be tamed and one joins raids.
 */
public interface OceanAnimal extends GeoEntity {
   AnimalVisuals visuals();

   /** Texture of a freshly spawned animal, a file name in {@code textures/entities}. */
   String defaultTexture();

   /** The animation for how the animal moves right now. Runs on the client, every frame. */
   RawAnimation movementAnimation(AnimationTest<?> state);

   /** Ticks it takes to blend from one animation into the next. */
   default int animationBlendTicks() {
      return 4;
   }

   default boolean hasBiteAnimation() {
      return true;
   }

   default String getTexture() {
      return this.visuals().texture();
   }

   default void setTexture(String texture) {
      this.visuals().setTexture(texture);
   }

   /** Plays an animation on every client that sees this animal, until it ends or {@link AnimalVisuals#REST} is set. */
   default void setAnimation(String animation) {
      this.visuals().play(animation);
   }

   @Override
   default void registerControllers(ControllerRegistrar controllers) {
      this.visuals().registerControllers(controllers);
   }

   @Override
   default AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.visuals().cache();
   }
}
