package net.mcreator.sharks.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;

/** Shorthand for the goals that repeat in long lists. Lists take consecutive priorities, starting at the given one. */
public final class OceanGoals {
   private OceanGoals() {
   }

   @SafeVarargs
   public static void flee(PathfinderMob mob, int firstPriority, float distance, double speed, double sprintSpeed, Class<? extends LivingEntity>... enemies) {
      for (int i = 0; i < enemies.length; i++) {
         mob.goalSelector.addGoal(firstPriority + i, new AvoidEntityGoal<>(mob, enemies[i], distance, speed, sprintSpeed));
      }
   }

   @SafeVarargs
   public static void watch(PathfinderMob mob, int firstPriority, float distance, Class<? extends LivingEntity>... others) {
      for (int i = 0; i < others.length; i++) {
         mob.goalSelector.addGoal(firstPriority + i, new LookAtPlayerGoal(mob, others[i], distance));
      }
   }

   public static void roam(PathfinderMob mob, int priority) {
      mob.goalSelector.addGoal(priority, new RandomSwimmingGoal(mob, 1.0, 40));
   }
}
