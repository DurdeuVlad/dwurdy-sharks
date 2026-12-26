package net.mcreator.sharks.entity.ai;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.AABB;

/**
 * The living things within a distance of one animal, searched at most once a tick and shared by all its goals that look
 * equally far. An animal that fears ten species used to search the same water ten times.
 */
final class Surroundings {
   private final PathfinderMob mob;
   private final double distance;
   private int users;
   private long searchedAt = -1;
   private AABB searched;
   private List<LivingEntity> found = List.of();

   private Surroundings(PathfinderMob mob, double distance) {
      this.mob = mob;
      this.distance = distance;
   }

   /** What the animal's other goals with this distance already share, or something new for the first of them. */
   static Surroundings share(PathfinderMob mob, double distance) {
      Surroundings shared = mob.goalSelector.getAvailableGoals().stream()
         .map(wrapped -> wrapped.getGoal() instanceof FleeGoal<?> goal ? goal.surroundings() : null)
         .filter(other -> other != null && other.distance == distance).findFirst().orElseGet(() -> new Surroundings(mob, distance));
      shared.users++;
      return shared;
   }

   /** A goal that is alone with its distance has nothing to share: Minecraft's search for one species is quicker then. */
   boolean isShared() {
      return this.users > 1;
   }

   boolean contain(Class<? extends LivingEntity> type, Predicate<LivingEntity> filter) {
      this.search();
      for (LivingEntity other : this.found) {
         if (type.isInstance(other) && filter.test(other)) {
            return true;
         }
      }
      return false;
   }

   private void search() {
      long now = this.mob.level().getGameTime();
      // As wide and as flat as the area Minecraft's own goal looks at.
      AABB area = this.mob.getBoundingBox().inflate(this.distance, 3.0, this.distance);
      if (now != this.searchedAt || !area.equals(this.searched)) {
         this.searchedAt = now;
         this.searched = area;
         this.found = this.mob.level().getEntitiesOfClass(LivingEntity.class, area, other -> other != this.mob);
      }
   }
}
