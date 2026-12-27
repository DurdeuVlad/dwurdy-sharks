package com.dwurdy.sharks.block;

import com.dwurdy.sharks.init.DwurdySharksModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

/** A land mine waiting for a step, a touch, a shot or a redstone signal. */
public class LandMineBlock extends MineBlock {
   public LandMineBlock() {
      super(Properties.of());
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return DwurdySharksModBlockEntities.LAND_MINE.get().create(pos, state);
   }

   // ---- it needs solid ground ----

   @Override
   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return level.getBlockState(pos.below()).canOcclude();
   }

   @Override
   public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      if (side == Direction.DOWN && !state.canSurvive(level, pos)) {
         level.scheduleTick(pos, this, 1);
      }
      return super.updateShape(state, side, neighbor, level, pos, neighborPos);
   }

   @Override
   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (!state.canSurvive(level, pos)) {
         level.destroyBlock(pos, false);
         popResource(level, pos, new ItemStack(this));
      }
   }

   @Override
   public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
      return List.of(new ItemStack(this));
   }

   // ---- what sets it off ----

   @Override
   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
      super.onPlace(state, level, pos, oldState, moving);
      triggerIfPowered(level, pos);
   }

   @Override
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean moving) {
      super.neighborChanged(state, level, pos, neighbor, neighborPos, moving);
      triggerIfPowered(level, pos);
   }

   private static void triggerIfPowered(Level level, BlockPos pos) {
      if (level.hasNeighborSignal(pos)) {
         LandMine.trigger(level, pos);
      }
   }

   @Override
   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (LandMine.canTrigger(entity)) {
         LandMine.trigger(level, pos);
      }
   }

   @Override
   public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
      if (LandMine.canTrigger(entity)) {
         LandMine.trigger(level, pos);
      }
   }

   @Override
   public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
      LandMine.trigger(level, hit.getBlockPos());
   }

   @Override
   public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      LandMine.trigger(level, pos);
      return InteractionResult.SUCCESS;
   }
}
