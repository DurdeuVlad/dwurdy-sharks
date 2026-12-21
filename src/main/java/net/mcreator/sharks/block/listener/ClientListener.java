package net.mcreator.sharks.block.listener;

import net.mcreator.sharks.block.renderer.LandMinePrimedTileRenderer;
import net.mcreator.sharks.block.renderer.LandMineTileRenderer;
import net.mcreator.sharks.block.renderer.SharkPlushieTileRenderer;
import net.mcreator.sharks.init.DwurdySharksModBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers;

@EventBusSubscriber(
   modid = "dwurdysharks",
   value = {Dist.CLIENT},
   bus = Bus.MOD
)
public class ClientListener {
   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public static void registerRenderers(RegisterRenderers event) {
      event.registerBlockEntityRenderer((BlockEntityType)DwurdySharksModBlockEntities.LAND_MINE.get(), context -> new LandMineTileRenderer());
      event.registerBlockEntityRenderer((BlockEntityType)DwurdySharksModBlockEntities.SHARK_PLUSH_BLOCK.get(), context -> new SharkPlushieTileRenderer());
      event.registerBlockEntityRenderer((BlockEntityType)DwurdySharksModBlockEntities.LAND_MINE_PRIMED.get(), context -> new LandMinePrimedTileRenderer());
   }
}
