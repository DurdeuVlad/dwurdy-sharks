package com.dwurdy.sharks.entity.ai;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

/** Hunted in the water, the animal swims to the nearest dry spot. */
public class EscapeToLandGoal extends Goal {
   private static final int SEARCH_DISTANCE = 16;
   private static final int SEARCH_HEIGHT = 4;
   private static final int RETRY_TICKS = 40;
   private static final int LOOK_INTERVAL_TICKS = 10;
   private final PathfinderMob animal;
   private final double speed;
   private final double dangerRange;
   private final TagKey<EntityType<?>> hunters;
   private int retryAt;
   @Nullable
   private BlockPos shore;

   public EscapeToLandGoal(PathfinderMob animal, double speed, double dangerRange, TagKey<EntityType<?>> hunters) {
      this.animal = animal;
      this.speed = speed;
      this.dangerRange = dangerRange;
      this.hunters = hunters;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   @Override
   public boolean canUse() {
      if (!this.animal.isInWater() || this.animal.tickCount < this.retryAt) {
         return false;
      }
      this.retryAt = this.animal.tickCount + LOOK_INTERVAL_TICKS;
      if (!this.isHunted()) {
         return false;
      }
      // Whatever comes of it, the search is not repeated right away.
      this.retryAt = this.animal.tickCount + RETRY_TICKS;
      Level level = this.animal.level();
      this.shore = BlockPos.findClosestMatch(this.animal.blockPosition(), SEARCH_DISTANCE, SEARCH_HEIGHT, pos -> isDrySpot(level, pos)).map(BlockPos::immutable).orElse(null);
      return this.shore != null;
   }

   private boolean isHunted() {
      return !this.animal.level().getEntitiesOfClass(LivingEntity.class, this.animal.getBoundingBox().inflate(this.dangerRange),
         other -> other.isAlive() && other.getType().is(this.hunters)).isEmpty();
   }

   private static boolean isDrySpot(Level level, BlockPos pos) {
      return level.isEmptyBlock(pos) && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
   }

   @Override
   public void start() {
      this.animal.getNavigation().moveTo(this.shore.getX() + 0.5, this.shore.getY(), this.shore.getZ() + 0.5, this.speed);
   }

   @Override
   public boolean canContinueToUse() {
      return !this.animal.getNavigation().isDone();
   }
}
