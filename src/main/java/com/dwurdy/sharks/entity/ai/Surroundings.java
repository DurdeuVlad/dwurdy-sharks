package com.dwurdy.sharks.entity.ai;

import java.lang.ref.WeakReference;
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
   /** Weak, so that an animal that stopped thinking, in a chunk nobody is near, does not keep others in memory that are long gone. */
   private WeakReference<List<LivingEntity>> found = new WeakReference<>(null);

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
      for (LivingEntity other : this.search()) {
         if (type.isInstance(other) && filter.test(other)) {
            return true;
         }
      }
      return false;
   }

   private List<LivingEntity> search() {
      long now = this.mob.level().getGameTime();
      // As wide and as flat as the area Minecraft's own goal looks at.
      AABB area = this.mob.getBoundingBox().inflate(this.distance, 3.0, this.distance);
      List<LivingEntity> current = this.found.get();
      if (current == null || now != this.searchedAt || !area.equals(this.searched)) {
         this.searchedAt = now;
         this.searched = area;
         current = this.mob.level().getEntitiesOfClass(LivingEntity.class, area, other -> other != this.mob);
         this.found = new WeakReference<>(current);
      }
      return current;
   }
}
