package com.dwurdy.sharks.block;

import com.dwurdy.sharks.init.DwurdySharksModBlockEntities;
import com.mojang.serialization.MapCodec;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

/** A land mine waiting for a step, a touch, a shot or a redstone signal. */
public class LandMineBlock extends MineBlock {
   private static final MapCodec<LandMineBlock> CODEC = simpleCodec(LandMineBlock::new);

   public LandMineBlock(Properties properties) {
      super(properties);
   }

   @Override
   protected MapCodec<LandMineBlock> codec() {
      return CODEC;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return DwurdySharksModBlockEntities.LAND_MINE.get().create(pos, state);
   }

   // ---- it needs solid ground ----

   @Override
   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return level.getBlockState(pos.below()).canOcclude();
   }

   @Override
   protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos neighborPos,
      BlockState neighbor, RandomSource random) {
      if (side == Direction.DOWN && !state.canSurvive(level, pos)) {
         ticks.scheduleTick(pos, this, 1);
      }
      return super.updateShape(state, level, ticks, pos, side, neighborPos, neighbor, random);
   }

   @Override
   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (!state.canSurvive(level, pos)) {
         level.destroyBlock(pos, false);
         popResource(level, pos, new ItemStack(this));
      }
   }

   @Override
   protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
      return List.of(new ItemStack(this));
   }

   // ---- what sets it off ----

   @Override
   protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
      super.onPlace(state, level, pos, oldState, moving);
      triggerIfPowered(level, pos);
   }

   @Override
   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, @Nullable Orientation orientation, boolean moving) {
      super.neighborChanged(state, level, pos, neighbor, orientation, moving);
      triggerIfPowered(level, pos);
   }

   private static void triggerIfPowered(Level level, BlockPos pos) {
      if (level.hasNeighborSignal(pos)) {
         LandMine.trigger(level, pos);
      }
   }

   @Override
   protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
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
   protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
      LandMine.trigger(level, hit.getBlockPos());
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      LandMine.trigger(level, pos);
      return InteractionResult.SUCCESS;
   }
}
