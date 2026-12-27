package com.dwurdy.sharks.init;

import com.dwurdy.sharks.block.AnimatedBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class DwurdySharksModBlockEntities {
   public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "dwurdysharks");
   public static final RegistryObject<BlockEntityType<AnimatedBlockEntity>> LAND_MINE = register(DwurdySharksModBlocks.LAND_MINE, "Land Mine");
   public static final RegistryObject<BlockEntityType<AnimatedBlockEntity>> SHARK_PLUSH_BLOCK = register(DwurdySharksModBlocks.SHARK_PLUSH_BLOCK, "Shark Plush");
   public static final RegistryObject<BlockEntityType<AnimatedBlockEntity>> LAND_MINE_PRIMED = register(DwurdySharksModBlocks.LAND_MINE_PRIMED, "Land Mine");

   private DwurdySharksModBlockEntities() {
   }

   private static RegistryObject<BlockEntityType<AnimatedBlockEntity>> register(RegistryObject<Block> block, String title) {
      ResourceLocation id = block.getId();
      return REGISTRY.register(id.getPath(), () -> BlockEntityType.Builder.of(
         (pos, state) -> new AnimatedBlockEntity(type(id), pos, state, Component.literal(title)), block.get()).build(null));
   }

   @SuppressWarnings("unchecked")
   private static BlockEntityType<AnimatedBlockEntity> type(ResourceLocation id) {
      return (BlockEntityType<AnimatedBlockEntity>)BuiltInRegistries.BLOCK_ENTITY_TYPE.get(id);
   }
}
