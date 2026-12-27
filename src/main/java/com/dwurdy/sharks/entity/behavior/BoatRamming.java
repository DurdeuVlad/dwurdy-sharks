package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;

/**
 * behavior.sharksAttackBoats: large sharks that nobody tamed seek out boats with someone in them and ram them until
 * they break. The wide search runs every 20 ticks, but a boat in reach is rammed every tick, because boats recover one
 * point of damage per tick and slow hits would never break them. Empty boats are safe, so harbour decorations survive,
 * and pets spare their owner's boat. Named sharks do take part, on purpose: they are the border guards this is for.
 */
public final class BoatRamming {
   private static final int INTERVAL_TICKS = 20;
   private static final double RAM_DISTANCE = 2.5;
   private static final float MIN_DAMAGE = 2.0F;
   private static final float SHARE_OF_BITE = 0.25F;

   private BoatRamming() {
   }

   public static void tick(Mob shark) {
      if (DwurdySharksConfig.SHARKS_ATTACK_BOATS.get()) {
         ram(shark, Nearby.isTurnOf(shark, INTERVAL_TICKS));
      }
   }

   /** Rams the nearest boat in reach. With {@code wideSearch} the shark also looks for boats further away and swims there. */
   public static void ram(Mob shark, boolean wideSearch) {
      if (!shark.is(DwurdySharksEntityTypeTags.LARGE_SHARKS)
         || shark instanceof TamableAnimal pet && pet.isTame()
         || !isInOrOnWater(shark)) {
         return;
      }

      double range = wideSearch ? shark.getAttributeValue(Attributes.FOLLOW_RANGE) : RAM_DISTANCE + 1.0;
      AbstractBoat boat = Nearby.closest(shark, shark.level().getEntitiesOfClass(AbstractBoat.class, shark.getBoundingBox().inflate(range), AbstractBoat::isVehicle));
      if (boat == null) {
         return;
      }
      if (shark.distanceToSqr(boat) <= RAM_DISTANCE * RAM_DISTANCE) {
         float bite = (float)shark.getAttributeValue(Attributes.ATTACK_DAMAGE);
         boat.hurt(shark.damageSources().mobAttack(shark), Math.max(MIN_DAMAGE, bite * SHARE_OF_BITE));
      } else if (wideSearch) {
         shark.getNavigation().moveTo(boat.getX(), boat.getY(), boat.getZ(), 1.0);
      }
   }

   /** Vanilla boats pick up any small animal they touch. Ours get out again. */
   public static void leaveBoat(Mob animal) {
      if (animal.getVehicle() instanceof AbstractBoat) {
         animal.stopRiding();
      }
   }

   /**
    * Ramming lifts the shark onto the waterline, where {@code isInWaterOrBubble} says no. Water within a block below
    * the body counts as well.
    */
   private static boolean isInOrOnWater(Mob shark) {
      if (shark.isInWater()) {
         return true;
      }
      Level level = shark.level();
      double bottom = shark.getBoundingBox().minY;
      return level.getFluidState(BlockPos.containing(shark.getX(), bottom - 0.01, shark.getZ())).is(FluidTags.WATER)
         || level.getFluidState(BlockPos.containing(shark.getX(), bottom - 1.01, shark.getZ())).is(FluidTags.WATER);
   }
}
