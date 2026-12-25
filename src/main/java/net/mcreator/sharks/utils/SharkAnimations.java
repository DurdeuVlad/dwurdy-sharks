package net.mcreator.sharks.utils;

import com.geckolib.animation.AnimationController;

public final class SharkAnimations {
   private SharkAnimations() {
   }

   /** True when nothing is playing: never started, or a one-shot animation such as a bite ran to its end. */
   public static boolean isStopped(AnimationController<?> controller) {
      return !controller.isAnimatingBones() || controller.hasAnimationFinished();
   }
}
