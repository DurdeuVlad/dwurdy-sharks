package com.dwurdy.sharks.init;

import static com.dwurdy.sharks.init.DwurdySharksModItems.*;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.DeferredRegister;

/** The creative tab. Its items stand in the order of this list. */
public final class DwurdySharksModTabs {
   public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "dwurdysharks");
   private static final List<Supplier<? extends ItemLike>> CONTENTS = List.of(
      AXODILE_SPAWN_EGG, BASKING_SHARK_SPAWN_EGG, BARRACUDA_SPAWN_EGG, BLACKTIP_REEF_SHARK_SPAWN_EGG, BLUE_SHARK_SPAWN_EGG,
      BONNETHEAD_SHARK_SPAWN_EGG, BULL_SHARK_SPAWN_EGG, COOKIECUTTER_SHARK_SPAWN_EGG, GREATER_AXODILE_SPAWN_EGG,
      GREATWHITESHARK_SPAWN_EGG, GREENLAND_SHARK_SPAWN_EGG, KRILL_SPAWN_EGG, LAND_SHARK_SPAWN_EGG, LEMON_SHARK_SPAWN_EGG,
      MAKO_SHARK_SPAWN_EGG, MEGALODON_SPAWN_EGG, NURSE_SHARK_SPAWN_EGG, TIGER_SHARK_SPAWN_EGG, PILOT_FISH_SPAWN_EGG, REMORA_SPAWN_EGG,
      THALASSOGER_SPAWN_EGG, WHALE_SHARK_SPAWN_EGG, WHITETIP_SHARK_SPAWN_EGG, ANGELSHARK_SPAWN_EGG, GOBLIN_SHARK_SPAWN_EGG,
      LEOPARD_SHARK_SPAWN_EGG, MEGAMOUTH_SHARK_SPAWN_EGG, SARDINE_SPAWN_EGG, SHOAL_SPAWN_EGG, SAWSHARK_SPAWN_EGG, SEA_LION_SPAWN_EGG,
      SHARK_MINION_SPAWN_EGG, THRESHER_SHARK_SPAWN_EGG, AXOLEATHER, AXOSCUTE, BARRACUDA_BUCKET,
      BLACKTIP_REEF_SHARK_BUCKET, BONNETHEAD_SHARK_BUCKET, COOKIECUTTER_SHARK_BUCKET, LEOPARD_SHARK_BUCKET, PILOT_FISH_BUCKET, REMORA_BUCKET,
      SARDINE_BUCKET, SAWSHARK_BUCKET,
      CELLOPHANE_NOODLES, COOKIECUTTER_SHARK_LIVE, FISH_BROTH, FISH_BUCKET, JAGGED_HELMET, JAGGED_CHESTPLATE, JAGGED_LEGGINGS,
      JAGGED_BOOTS, KRILL_ITEM, KRILL_BUCKET, KRILL_CAKE, KRILL_NOODLES, DwurdySharksModBlocks.LAND_MINE, DENT, MAELSTROM,
      MAELSTROM_BOW, SHARK_TOOTH_CLUB, SPETUM, RAW_BARRACUDA, COOKED_BARRACUDA, RAW_PILOT_FISH, COOKED_PILOT_FISH,
      RAW_SARDINE, COOKED_SARDINE, SHARK_FIN,
      DwurdySharksModBlocks.SHARK_PLUSH_BLOCK, SHARK_TOOTH, MEGALODON_TOOTH, SHARK_FIN_SOUP, SOUP_SHARKFIN, STARCH, SUCKER,
      MUTATED_EGG, EGG_CAPSULE);

   static {
      REGISTRY.register("dwurdy_sharks", () -> CreativeModeTab.builder()
         .title(Component.translatable("item_group.dwurdysharks.dwurdy_sharks"))
         .icon(() -> new ItemStack(DwurdySharksModBlocks.SHARK_PLUSH_BLOCK.get()))
         .displayItems((parameters, tab) -> CONTENTS.forEach(item -> tab.accept(item.get())))
         .build());
   }

   private DwurdySharksModTabs() {
   }
}
