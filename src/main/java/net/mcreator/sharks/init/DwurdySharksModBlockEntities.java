package net.mcreator.sharks.init;

import net.mcreator.sharks.block.entity.LandMinePrimedTileEntity;
import net.mcreator.sharks.block.entity.LandMineTileEntity;
import net.mcreator.sharks.block.entity.SharkPlushieTileEntity;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class DwurdySharksModBlockEntities {
   public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "dwurdysharks");
   public static final RegistryObject<BlockEntityType<?>> LAND_MINE = register(
      "land_mine", DwurdySharksModBlocks.LAND_MINE, LandMineTileEntity::new
   );
   public static final RegistryObject<BlockEntityType<?>> SHARK_PLUSH_BLOCK = register(
      "shark_plush_block", DwurdySharksModBlocks.SHARK_PLUSH_BLOCK, SharkPlushieTileEntity::new
   );
   public static final RegistryObject<BlockEntityType<?>> LAND_MINE_PRIMED = register(
      "land_mine_primed", DwurdySharksModBlocks.LAND_MINE_PRIMED, LandMinePrimedTileEntity::new
   );

   private static RegistryObject<BlockEntityType<?>> register(
      String registryname, RegistryObject<Block> block, BlockEntitySupplier<?> supplier
   ) {
      return REGISTRY.register(registryname, () -> Builder.of(supplier, new Block[]{(Block)block.get()}).build(null));
   }
}
