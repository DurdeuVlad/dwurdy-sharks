package net.mcreator.sharks.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import javax.annotation.Nullable;
import net.mcreator.sharks.init.DwurdySharksModBlockEntities;
import net.mcreator.sharks.procedures.LandMineProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.minecraft.util.TriState;

public class LandMineBlock extends BaseEntityBlock implements SimpleWaterloggedBlock, EntityBlock {
   public static final IntegerProperty ANIMATION = IntegerProperty.create("animation", 0, 1);
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final MapCodec<LandMineBlock> CODEC = simpleCodec(LandMineBlock::new);

   public MapCodec<LandMineBlock> codec() {
      return CODEC;
   }

   public LandMineBlock(Properties properties) {
      super(
         properties
            .ignitedByLava()
            .mapColor(MapColor.FIRE)
            .sound(
               new DeferredSoundType(
                  1.0F,
                  1.0F,
                  () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.stone.break")),
                  () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.anvil.step")),
                  () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.coral_block.place")),
                  () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.coral_block.hit")),
                  () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.mud.fall"))
               )
            )
            .strength(3.0F, 0.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .pushReaction(PushReaction.DESTROY)
            .postProcess((bs, br, bp) -> bp)
            .emissiveRendering((bs, br, bp) -> true)
            .isRedstoneConductor((bs, br, bp) -> false)
      );
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(WATERLOGGED, false)
      );
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.INVISIBLE;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
      return ((BlockEntityType)DwurdySharksModBlockEntities.LAND_MINE.get()).create(blockPos, blockState);
   }

   public boolean propagatesSkylightDown(BlockState state) {
      return state.getFluidState().isEmpty();
   }

   public int getLightDampening(BlockState state) {
      return 0;
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((Direction)state.getValue(FACING)) {
         case NORTH -> Shapes.or(box(6.0, 1.0, 6.0, 10.0, 2.0, 10.0), box(5.0, 0.0, 5.0, 11.0, 1.0, 11.0));
         case EAST -> Shapes.or(box(6.0, 1.0, 6.0, 10.0, 2.0, 10.0), box(5.0, 0.0, 5.0, 11.0, 1.0, 11.0));
         case WEST -> Shapes.or(box(6.0, 1.0, 6.0, 10.0, 2.0, 10.0), box(5.0, 0.0, 5.0, 11.0, 1.0, 11.0));
         default -> Shapes.or(box(6.0, 1.0, 6.0, 10.0, 2.0, 10.0), box(5.0, 0.0, 5.0, 11.0, 1.0, 11.0));
      };
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{ANIMATION, FACING, WATERLOGGED});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
      return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())).setValue(WATERLOGGED, flag);
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(
      BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random
   ) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         ticks.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      if (facing == Direction.DOWN && !state.canSurvive(world, currentPos)) {
         ticks.scheduleTick(currentPos, this, 1);
      }

      return super.updateShape(state, world, ticks, currentPos, facing, facingPos, facingState, random);
   }

   public PathType getBlockPathType(BlockState state, BlockGetter world, BlockPos pos, Mob entity) {
      return PathType.WALKABLE;
   }

   public TriState canSustainPlant(BlockState state, BlockGetter world, BlockPos pos, Direction direction, BlockState plant) {
      return TriState.TRUE;
   }

   public boolean canConnectRedstone(BlockState state, BlockGetter world, BlockPos pos, Direction side) {
      return true;
   }

   protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      return world.getBlockState(pos.below()).canOcclude();
   }

   public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
      return List.of(new ItemStack(this));
   }

   public void onPlace(BlockState blockstate, Level world, BlockPos pos, BlockState oldState, boolean moving) {
      super.onPlace(blockstate, world, pos, oldState, moving);
      if (world.hasNeighborSignal(pos)) {
         LandMineProcedure.trigger(world, pos);
      }
   }

   public void neighborChanged(BlockState blockstate, Level world, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean moving) {
      super.neighborChanged(blockstate, world, pos, neighborBlock, orientation, moving);
      if (world.hasNeighborSignal(pos)) {
         LandMineProcedure.trigger(world, pos);
      }
   }

   public void tick(BlockState blockstate, ServerLevel world, BlockPos pos, RandomSource random) {
      super.tick(blockstate, world, pos, random);
      if (!blockstate.canSurvive(world, pos)) {
         world.destroyBlock(pos, false);
         popResource(world, pos, new ItemStack(this));
      }
   }

   public void entityInside(
      BlockState blockstate, Level world, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean isPrecise
   ) {
      super.entityInside(blockstate, world, pos, entity, effects, isPrecise);
      if (LandMineProcedure.canTrigger(entity)) {
         LandMineProcedure.trigger(world, pos);
      }
   }

   public void stepOn(Level world, BlockPos pos, BlockState blockstate, Entity entity) {
      super.stepOn(world, pos, blockstate, entity);
      if (LandMineProcedure.canTrigger(entity)) {
         LandMineProcedure.trigger(world, pos);
      }
   }

   public void onProjectileHit(Level world, BlockState blockstate, BlockHitResult hit, Projectile entity) {
      LandMineProcedure.trigger(world, hit.getBlockPos());
   }

   public InteractionResult useWithoutItem(BlockState blockstate, Level world, BlockPos pos, Player entity, BlockHitResult hit) {
      super.useWithoutItem(blockstate, world, pos, entity, hit);
      LandMineProcedure.trigger(world, pos);
      return InteractionResult.SUCCESS;
   }
}
