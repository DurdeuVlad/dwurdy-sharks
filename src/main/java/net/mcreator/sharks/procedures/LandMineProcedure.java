package net.mcreator.sharks.procedures;

import net.mcreator.sharks.block.LandMineBlock;
import net.mcreator.sharks.block.LandMinePrimedBlock;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Arms and detonates land mines. The fuse is a scheduled block tick, which is saved with the chunk,
 * so a mine set off just before a restart still goes off and one that was mined away does not.
 */
public final class LandMineProcedure {
   private LandMineProcedure() {
   }

   public static void trigger(Level world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      if (!(world instanceof ServerLevel level) || !(state.getBlock() instanceof LandMineBlock)
         || !DwurdySharksConfig.LAND_MINE_ENABLED.get()) {
         return;
      }
      Block primed = DwurdySharksModBlocks.LAND_MINE_PRIMED.get();
      level.setBlock(pos, primed.defaultBlockState()
         .setValue(LandMinePrimedBlock.ANIMATION, 1)
         .setValue(LandMinePrimedBlock.FACING, state.getValue(LandMineBlock.FACING))
         .setValue(LandMinePrimedBlock.WATERLOGGED, state.getValue(LandMineBlock.WATERLOGGED)), 3);
      level.playSound(null, pos, SoundEvents.BAMBOO_WOOD_BUTTON_CLICK_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
      scheduleFuse(level, pos, primed);
   }

   public static void scheduleFuse(Level level, BlockPos pos, Block primed) {
      if (!level.isClientSide() && !level.getBlockTicks().hasScheduledTick(pos, primed)) {
         level.scheduleTick(pos, primed, DwurdySharksConfig.LAND_MINE_FUSE_TICKS.get());
      }
   }

   public static void detonate(ServerLevel level, BlockPos pos) {
      BlockState primed = level.getBlockState(pos);
      if (!DwurdySharksConfig.LAND_MINE_ENABLED.get() && primed.getBlock() instanceof LandMinePrimedBlock) {
         // Switched off while the fuse was burning: the mine goes back to sleep.
         level.setBlock(pos, DwurdySharksModBlocks.LAND_MINE.get().defaultBlockState()
            .setValue(LandMineBlock.FACING, primed.getValue(LandMinePrimedBlock.FACING))
            .setValue(LandMineBlock.WATERLOGGED, primed.getValue(LandMinePrimedBlock.WATERLOGGED)), 3);
         return;
      }
      level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
      level.explode(null, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5,
         DwurdySharksConfig.LAND_MINE_POWER.get().floatValue(),
         DwurdySharksConfig.LAND_MINE_BREAKS_BLOCKS.get() ? ExplosionInteraction.BLOCK : ExplosionInteraction.NONE);
   }

   /** Loot lying on a mine should not set it off. */
   public static boolean canTrigger(Entity entity) {
      return !entity.isSpectator() && !(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrb);
   }
}
