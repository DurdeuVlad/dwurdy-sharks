package com.dwurdy.sharks.entity.ai;

import java.util.EnumSet;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;

/** Told to stay, the animal stays, also in the water. Minecraft's own goal only works for animals that sit on the ground. */
public class StayGoal extends Goal {
   private final TamableAnimal animal;

   public StayGoal(TamableAnimal animal) {
      this.animal = animal;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
   }

   @Override
   public boolean canUse() {
      return this.animal.isTame() && this.animal.isOrderedToSit();
   }

   @Override
   public void start() {
      this.animal.setTarget(null);
      this.animal.getNavigation().stop();
      this.animal.setInSittingPose(true);
   }

   @Override
   public void stop() {
      this.animal.setInSittingPose(false);
   }
}
