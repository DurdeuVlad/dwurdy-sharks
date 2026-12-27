package com.dwurdy.sharks.init;

import com.dwurdy.sharks.block.LandMineBlock;
import com.dwurdy.sharks.block.LandMinePrimedBlock;
import com.dwurdy.sharks.block.SharkPlushieBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class DwurdySharksModBlocks {
   public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, "dwurdysharks");
   public static final RegistryObject<Block> LAND_MINE = REGISTRY.register("land_mine", LandMineBlock::new);
   public static final RegistryObject<Block> SHARK_PLUSH_BLOCK = REGISTRY.register("shark_plush_block", SharkPlushieBlock::new);
   public static final RegistryObject<Block> LAND_MINE_PRIMED = REGISTRY.register("land_mine_primed", LandMinePrimedBlock::new);

   private DwurdySharksModBlocks() {
   }
}
