package net.mcreator.sharks.init;

import javax.annotation.Nullable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

@EventBusSubscriber
public class DwurdySharksModTrades {
   private static final int EXPERT = 4;

   @SubscribeEvent
   public static void registerTrades(VillagerTradesEvent event) {
      if (event.getType() == VillagerProfession.SHEPHERD) {
         event.getTrades().get(EXPERT).add(new SharkPlushListing());
      }
   }

   /** Reads the config when a villager learns the trade: trades are registered before a world's config is loaded. */
   private static final class SharkPlushListing implements VillagerTrades.ItemListing {
      @Nullable
      @Override
      public MerchantOffer getOffer(Entity trader, RandomSource random) {
         if (!DwurdySharksConfig.PLUSH_TRADE_ENABLED.get()) {
            return null;
         }
         return new MerchantOffer(new ItemCost(Items.EMERALD, DwurdySharksConfig.PLUSH_TRADE_EMERALDS.get()),
            new ItemStack(DwurdySharksModBlocks.SHARK_PLUSH_BLOCK.get()), 10, 10, 0.05F);
      }
   }
}
