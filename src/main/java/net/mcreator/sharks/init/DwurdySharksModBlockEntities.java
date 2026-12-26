package net.mcreator.sharks.init;

import net.mcreator.sharks.block.AnimatedBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DwurdySharksModBlockEntities {
   public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "dwurdysharks");
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnimatedBlockEntity>> LAND_MINE = register(DwurdySharksModBlocks.LAND_MINE, "Land Mine");
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnimatedBlockEntity>> SHARK_PLUSH_BLOCK = register(DwurdySharksModBlocks.SHARK_PLUSH_BLOCK, "Shark Plush");
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnimatedBlockEntity>> LAND_MINE_PRIMED = register(DwurdySharksModBlocks.LAND_MINE_PRIMED, "Land Mine");

   private DwurdySharksModBlockEntities() {
   }

   private static DeferredHolder<BlockEntityType<?>, BlockEntityType<AnimatedBlockEntity>> register(DeferredBlock<Block> block, String title) {
      return REGISTRY.register(block.getId().getPath(), id -> BlockEntityType.Builder.of(
         (pos, state) -> new AnimatedBlockEntity(type(id), pos, state, Component.literal(title)), block.get()).build(null));
   }

   @SuppressWarnings("unchecked")
   private static BlockEntityType<AnimatedBlockEntity> type(ResourceLocation id) {
      return (BlockEntityType<AnimatedBlockEntity>)BuiltInRegistries.BLOCK_ENTITY_TYPE.get(id);
   }
}
