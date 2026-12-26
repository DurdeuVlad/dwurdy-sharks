package net.mcreator.sharks.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.TriState;

/** What a land mine is made of, whether it sleeps or burns. */
abstract class MineBlock extends AnimatedBlock {
   private static final VoxelShape SHAPE = Shapes.or(box(6.0, 1.0, 6.0, 10.0, 2.0, 10.0), box(5.0, 0.0, 5.0, 11.0, 1.0, 11.0));
   private static final SoundType SOUND = new SoundType(1.0F, 1.0F,
      SoundEvents.STONE_BREAK, SoundEvents.ANVIL_STEP, SoundEvents.CORAL_BLOCK_PLACE, SoundEvents.CORAL_BLOCK_HIT, SoundEvents.MUD_FALL);

   MineBlock(Properties properties) {
      super(properties
         .ignitedByLava()
         .mapColor(MapColor.FIRE)
         .sound(SOUND)
         .strength(3.0F, 0.0F)
         .requiresCorrectToolForDrops()
         .hasPostProcess((state, level, pos) -> true)
         .emissiveRendering((state, level, pos) -> true), SHAPE);
   }

   @Override
   public PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
      return PathType.WALKABLE;
   }

   @Override
   public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction side, BlockState plant) {
      return TriState.TRUE;
   }

   @Override
   public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction side) {
      return true;
   }
}
