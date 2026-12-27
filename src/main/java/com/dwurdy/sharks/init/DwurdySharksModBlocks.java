package com.dwurdy.sharks.init;

import com.dwurdy.sharks.block.LandMineBlock;
import com.dwurdy.sharks.block.LandMinePrimedBlock;
import com.dwurdy.sharks.block.SharkPlushieBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DwurdySharksModBlocks {
   public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks("dwurdysharks");
   public static final DeferredBlock<Block> LAND_MINE = REGISTRY.registerBlock("land_mine", LandMineBlock::new);
   public static final DeferredBlock<Block> SHARK_PLUSH_BLOCK = REGISTRY.registerBlock("shark_plush_block", SharkPlushieBlock::new);
   public static final DeferredBlock<Block> LAND_MINE_PRIMED = REGISTRY.registerBlock("land_mine_primed", LandMinePrimedBlock::new);

   private DwurdySharksModBlocks() {
   }
}
