package net.mcreator.sharks.init;

import com.mojang.serialization.MapCodec;
import net.mcreator.sharks.DwurdySharksMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Lets data files use numbers from the config. */
public final class DwurdySharksModNumberProviders {
   public static final DeferredRegister<MapCodec<? extends NumberProvider>> REGISTRY =
      DeferredRegister.create(Registries.LOOT_NUMBER_PROVIDER_TYPE, DwurdySharksMod.MODID);

   static {
      REGISTRY.register("shark_plush_price", () -> SharkPlushPrice.CODEC);
   }

   private DwurdySharksModNumberProviders() {
   }

   /** The price of the shark plushie, asked for when a shepherd learns the trade. The game drops an offer that costs nothing. */
   public record SharkPlushPrice() implements NumberProvider {
      public static final MapCodec<SharkPlushPrice> CODEC = MapCodec.unit(new SharkPlushPrice());

      @Override
      public MapCodec<SharkPlushPrice> codec() {
         return CODEC;
      }

      @Override
      public float getFloat(LootContext context) {
         return DwurdySharksConfig.PLUSH_TRADE_ENABLED.get() ? DwurdySharksConfig.PLUSH_TRADE_EMERALDS.get() : 0;
      }
   }
}
