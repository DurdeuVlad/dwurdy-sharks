package net.mcreator.sharks.init;

import net.mcreator.sharks.block.LandMineBlock;
import net.mcreator.sharks.block.LandMinePrimedBlock;
import net.mcreator.sharks.block.SharkPlushieBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;


public class DwurdySharksModBlocks {
   public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, "dwurdysharks");
   public static final RegistryObject<Block> LAND_MINE = REGISTRY.register("land_mine", LandMineBlock::new);
   public static final RegistryObject<Block> SHARK_PLUSH_BLOCK = REGISTRY.register("shark_plush_block", SharkPlushieBlock::new);
   public static final RegistryObject<Block> LAND_MINE_PRIMED = REGISTRY.register("land_mine_primed", LandMinePrimedBlock::new);
}
