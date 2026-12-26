package net.mcreator.sharks.entity.ai;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

/** Swims away from one kind of enemy, exactly like Minecraft's goal, but only searches when such an enemy is near. */
public class FleeGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
   private final Surroundings surroundings;
   private final TargetingConditions feared;

   public FleeGoal(PathfinderMob mob, Class<T> enemy, float distance, double speed, double sprintSpeed) {
      super(mob, enemy, distance, speed, sprintSpeed);
      this.feared = TargetingConditions.forCombat().range(distance).selector(EntitySelector.NO_CREATIVE_OR_SPECTATOR::test);
      this.surroundings = Surroundings.share(mob, distance);
   }

   Surroundings surroundings() {
      return this.surroundings;
   }

   @Override
   public boolean canUse() {
      return (!this.surroundings.isShared() || this.surroundings.contain(this.avoidClass, other -> this.feared.test(this.mob, other))) && super.canUse();
   }
}
