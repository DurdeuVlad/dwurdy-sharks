package net.mcreator.sharks.init;

import java.util.List;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.common.BasicItemListing;
import net.minecraftforge.event.village.VillagerTradesEvent;

@EventBusSubscriber
public class DwurdySharksModTrades {
   @SubscribeEvent
   public static void registerTrades(VillagerTradesEvent event) {
      if (event.getType() == VillagerProfession.SHEPHERD) {
         ((List)event.getTrades().get(4))
            .add(new BasicItemListing(new ItemStack(Items.EMERALD, 29), new ItemStack((ItemLike)DwurdySharksModBlocks.SHARK_PLUSH_BLOCK.get()), 10, 10, 0.05F));
      }
   }
}
