package net.mcreator.sharks.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.mcreator.sharks.init.DwurdySharksModBlockEntities;
import net.mcreator.sharks.init.DwurdySharksModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.util.DeferredSoundType;

/** A plush shark that squeaks when it is squeezed. */
public class SharkPlushieBlock extends AnimatedBlock {
   private static final MapCodec<SharkPlushieBlock> CODEC = simpleCodec(properties -> new SharkPlushieBlock());
   private static final SoundType SOUND = new DeferredSoundType(1.0F, 1.0F,
      () -> SoundEvents.WOOL_BREAK, () -> SoundEvents.WOOL_STEP, () -> SoundEvents.WOOL_PLACE, () -> SoundEvents.WOOL_HIT, DwurdySharksModSounds.SQUEAK);

   public SharkPlushieBlock() {
      super(Properties.of().ignitedByLava().sound(SOUND).strength(1.0F), box(3.0, 0.0, 3.0, 13.0, 7.0, 13.0));
   }

   @Override
   protected MapCodec<SharkPlushieBlock> codec() {
      return CODEC;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return DwurdySharksModBlockEntities.SHARK_PLUSH_BLOCK.get().create(pos, state);
   }

   /** Nobody should lose a plush, even if a data pack takes its loot table away. */
   @Override
   protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
      List<ItemStack> drops = super.getDrops(state, params);
      return drops.isEmpty() ? List.of(new ItemStack(this)) : drops;
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      level.setBlock(pos, state.setValue(ANIMATION, 1), Block.UPDATE_ALL);
      if (!level.isClientSide()) {
         level.playSound(null, pos, DwurdySharksModSounds.SQUEAK.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
      }
      return InteractionResult.SUCCESS;
   }
}
