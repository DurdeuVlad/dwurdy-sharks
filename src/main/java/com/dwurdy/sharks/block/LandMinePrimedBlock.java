package com.dwurdy.sharks.block;

import com.dwurdy.sharks.init.DwurdySharksModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;

/** A land mine whose fuse is burning. */
public class LandMinePrimedBlock extends MineBlock {
   private static final MapCodec<LandMinePrimedBlock> CODEC = simpleCodec(LandMinePrimedBlock::new);

   public LandMinePrimedBlock(Properties properties) {
      super(properties.noLootTable());
   }

   @Override
   protected MapCodec<LandMinePrimedBlock> codec() {
      return CODEC;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return DwurdySharksModBlockEntities.LAND_MINE_PRIMED.get().create(pos, state);
   }

   @Override
   protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
      super.onPlace(state, level, pos, oldState, moving);
      LandMine.scheduleFuse(level, pos, this);
   }

   @Override
   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      LandMine.detonate(level, pos);
   }

   /** Mines left primed by a restart under 1.4.1 and older have no fuse. Touching one lights it again. */
   @Override
   protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
      if (LandMine.canTrigger(entity)) {
         LandMine.scheduleFuse(level, pos, this);
      }
   }
}
