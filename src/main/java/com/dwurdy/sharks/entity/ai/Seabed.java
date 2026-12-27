package com.dwurdy.sharks.entity.ai;

import com.dwurdy.sharks.init.DwurdySharksBlockTags;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** The sand and gravel an angelshark lives in. */
public final class Seabed {
   private static final int SEARCH_DISTANCE = 32;
   private static final int SEARCH_HEIGHT = 5;

   private Seabed() {
   }

   public static boolean isLoose(BlockState state) {
      return state.is(DwurdySharksBlockTags.ANGELSHARK_BURROWS_IN);
   }

   /** The nearest place where the shark can dig, with water above it. */
   @Nullable
   public static BlockPos findNear(Mob shark) {
      return findNear(shark, SEARCH_DISTANCE);
   }

   @Nullable
   static BlockPos findNear(Mob shark, int distance) {
      Level level = shark.level();
      return BlockPos.findClosestMatch(shark.blockPosition(), distance, SEARCH_HEIGHT,
         pos -> isLoose(level.getBlockState(pos)) && level.getFluidState(pos.above()).is(FluidTags.WATER)).map(BlockPos::immutable).orElse(null);
   }

   /** The loose ground right below the shark, or null. A path through water counts as done up to a block above its end. */
   @Nullable
   static BlockState under(Mob shark) {
      BlockState at = shark.level().getBlockState(shark.blockPosition());
      BlockState state = isLoose(at) ? at : shark.level().getBlockState(BlockPos.containing(shark.getX(), shark.getY() - 1.0, shark.getZ()));
      return isLoose(state) ? state : null;
   }

   static void stirUp(Mob shark, int particles) {
      BlockState ground = under(shark);
      if (ground != null && shark.level() instanceof ServerLevel level) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), shark.getX(), shark.getY() + 0.2, shark.getZ(), particles, 0.5, 0.1, 0.5, 0.05);
      }
   }
}
