package net.mcreator.sharks.init;

import net.mcreator.sharks.item.AxoleatherItem;
import net.mcreator.sharks.item.AxoscuteItem;
import net.mcreator.sharks.item.CellophaneNoodlesItem;
import net.mcreator.sharks.item.CookedBarracudaItem;
import net.mcreator.sharks.item.CookedPilotFishItem;
import net.mcreator.sharks.item.CookiecutterSharkLiveItem;
import net.mcreator.sharks.item.DentItem;
import net.mcreator.sharks.item.EggCapsuleItem;
import net.mcreator.sharks.item.FishBrothItem;
import net.mcreator.sharks.item.GeoBlockItem;
import net.mcreator.sharks.item.JaggedItem;
import net.mcreator.sharks.item.KrillBucketItem;
import net.mcreator.sharks.item.KrillCakeItem;
import net.mcreator.sharks.item.KrillItemItem;
import net.mcreator.sharks.item.KrillNoodlesItem;
import net.mcreator.sharks.item.MaelstromBowItem;
import net.mcreator.sharks.item.MaelstromItem;
import net.mcreator.sharks.item.MegalodonToothItem;
import net.mcreator.sharks.item.MutatedEggItem;
import net.mcreator.sharks.item.RawBarracudaItem;
import net.mcreator.sharks.item.RawPilotFishItem;
import net.mcreator.sharks.item.SharkBucketItem;
import net.mcreator.sharks.item.SharkFinItem;
import net.mcreator.sharks.item.SharkFinSoupItem;
import net.mcreator.sharks.item.SharkMealItem;
import net.mcreator.sharks.item.SharkToothClubItem;
import net.mcreator.sharks.item.SharkToothItem;
import net.mcreator.sharks.item.SoupSharkfinItem;
import net.mcreator.sharks.item.SpetumItem;
import net.mcreator.sharks.item.StarchItem;
import net.mcreator.sharks.item.SuckerItem;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public class DwurdySharksModItems {
   public static final Items REGISTRY = DeferredRegister.createItems("dwurdysharks");
   public static final DeferredItem<Item> GREATWHITESHARK_SPAWN_EGG = spawnEgg("greatwhiteshark_spawn_egg", DwurdySharksModEntities.GREATWHITESHARK);
   public static final DeferredItem<Item> SHARK_FIN_SOUP = REGISTRY.registerItem("shark_fin_soup", SharkFinSoupItem::new);
   public static final DeferredItem<Item> NURSE_SHARK_SPAWN_EGG = spawnEgg("nurse_shark_spawn_egg", DwurdySharksModEntities.NURSE_SHARK);
   public static final DeferredItem<Item> FISH_BUCKET = REGISTRY.registerItem("fish_bucket", SharkMealItem::new);
   public static final DeferredItem<Item> REMORA_SPAWN_EGG = spawnEgg("remora_spawn_egg", DwurdySharksModEntities.REMORA);
   public static final DeferredItem<Item> SHARK_TOOTH = REGISTRY.registerItem("shark_tooth", SharkToothItem::new);
   public static final DeferredItem<Item> REMORA_BUCKET = REGISTRY.registerItem("remora_bucket", properties -> new SharkBucketItem(DwurdySharksModEntities.REMORA, properties));
   public static final DeferredItem<Item> SUCKER = REGISTRY.registerItem("sucker", SuckerItem::new);
   public static final DeferredItem<Item> LAND_MINE = REGISTRY.registerItem(
      DwurdySharksModBlocks.LAND_MINE.getId().getPath(), properties -> new GeoBlockItem(DwurdySharksModBlocks.LAND_MINE.get(), properties.useBlockDescriptionPrefix(), "landmine", "block/landminedefault")
   );
   public static final DeferredItem<Item> TIGER_SHARK_SPAWN_EGG = spawnEgg("tiger_shark_spawn_egg", DwurdySharksModEntities.TIGER_SHARK);
   public static final DeferredItem<Item> DENT = REGISTRY.registerItem("dent", DentItem::new);
   public static final DeferredItem<Item> FISH_BROTH = REGISTRY.registerItem("fish_broth", FishBrothItem::new);
   public static final DeferredItem<Item> AXODILE_SPAWN_EGG = spawnEgg("axodile_spawn_egg", DwurdySharksModEntities.AXODILE);
   public static final DeferredItem<Item> AXOLEATHER = REGISTRY.registerItem("axoleather", AxoleatherItem::new);
   public static final DeferredItem<Item> AXOSCUTE = REGISTRY.registerItem("axoscute", AxoscuteItem::new);
   public static final DeferredItem<Item> JAGGED_HELMET = REGISTRY.registerItem("jagged_helmet", JaggedItem.Helmet::new);
   public static final DeferredItem<Item> JAGGED_CHESTPLATE = REGISTRY.registerItem("jagged_chestplate", properties -> new JaggedItem(ArmorType.CHESTPLATE, properties));
   public static final DeferredItem<Item> JAGGED_LEGGINGS = REGISTRY.registerItem("jagged_leggings", properties -> new JaggedItem(ArmorType.LEGGINGS, properties));
   public static final DeferredItem<Item> JAGGED_BOOTS = REGISTRY.registerItem("jagged_boots", properties -> new JaggedItem(ArmorType.BOOTS, properties));
   public static final DeferredItem<Item> STARCH = REGISTRY.registerItem("starch", StarchItem::new);
   public static final DeferredItem<Item> CELLOPHANE_NOODLES = REGISTRY.registerItem("cellophane_noodles", CellophaneNoodlesItem::new);
   public static final DeferredItem<Item> BLUE_SHARK_SPAWN_EGG = spawnEgg("blue_shark_spawn_egg", DwurdySharksModEntities.BLUE_SHARK);
   public static final DeferredItem<Item> BONNETHEAD_SHARK_SPAWN_EGG = spawnEgg("bonnethead_shark_spawn_egg", DwurdySharksModEntities.BONNETHEAD_SHARK);
   public static final DeferredItem<Item> MAKO_SHARK_SPAWN_EGG = spawnEgg("mako_shark_spawn_egg", DwurdySharksModEntities.MAKO_SHARK);
   public static final DeferredItem<Item> BONNETHEAD_SHARK_BUCKET = REGISTRY.registerItem("bonnethead_shark_bucket", properties -> new SharkBucketItem(DwurdySharksModEntities.BONNETHEAD_SHARK, properties));
   public static final DeferredItem<Item> COOKIECUTTER_SHARK_SPAWN_EGG = spawnEgg("cookiecutter_shark_spawn_egg", DwurdySharksModEntities.COOKIECUTTER_SHARK);
   public static final DeferredItem<Item> COOKIECUTTER_SHARK_BUCKET = REGISTRY.registerItem("cookiecutter_shark_bucket", properties -> new SharkBucketItem(DwurdySharksModEntities.COOKIECUTTER_SHARK, properties));
   public static final DeferredItem<Item> BLACKTIP_REEF_SHARK_SPAWN_EGG = spawnEgg("blacktip_reef_shark_spawn_egg", DwurdySharksModEntities.BLACKTIP_REEF_SHARK);
   public static final DeferredItem<Item> BLACKTIP_REEF_SHARK_BUCKET = REGISTRY.registerItem("blacktip_reef_shark_bucket", properties -> new SharkBucketItem(DwurdySharksModEntities.BLACKTIP_REEF_SHARK, properties));
   public static final DeferredItem<Item> COOKIECUTTER_SHARK_LIVE = REGISTRY.registerItem("cookiecutter_shark_live", CookiecutterSharkLiveItem::new);
   public static final DeferredItem<Item> BASKING_SHARK_SPAWN_EGG = spawnEgg("basking_shark_spawn_egg", DwurdySharksModEntities.BASKING_SHARK);
   public static final DeferredItem<Item> BULL_SHARK_SPAWN_EGG = spawnEgg("bull_shark_spawn_egg", DwurdySharksModEntities.BULL_SHARK);
   public static final DeferredItem<Item> SHARK_PLUSH_BLOCK = REGISTRY.registerItem(
      DwurdySharksModBlocks.SHARK_PLUSH_BLOCK.getId().getPath(),
      properties -> new GeoBlockItem(DwurdySharksModBlocks.SHARK_PLUSH_BLOCK.get(), properties.useBlockDescriptionPrefix(), "blahaj", "block/blahaj")
   );
   public static final DeferredItem<Item> MEGALODON_SPAWN_EGG = spawnEgg("megalodon_spawn_egg", DwurdySharksModEntities.MEGALODON);
   public static final DeferredItem<Item> LAND_SHARK_SPAWN_EGG = spawnEgg("land_shark_spawn_egg", DwurdySharksModEntities.LAND_SHARK);
   public static final DeferredItem<Item> MUTATED_EGG = REGISTRY.registerItem("mutated_egg", MutatedEggItem::new);
   public static final DeferredItem<Item> LEMON_SHARK_SPAWN_EGG = spawnEgg("lemon_shark_spawn_egg", DwurdySharksModEntities.LEMON_SHARK);
   public static final DeferredItem<Item> SHARK_FIN = REGISTRY.registerItem("shark_fin", SharkFinItem::new);
   public static final DeferredItem<Item> THALASSOGER_SPAWN_EGG = spawnEgg("thalassoger_spawn_egg", DwurdySharksModEntities.THALASSOGER);
   public static final DeferredItem<Item> SOUP_SHARKFIN = REGISTRY.registerItem("soup_sharkfin", SoupSharkfinItem::new);
   public static final DeferredItem<Item> KRILL_SPAWN_EGG = spawnEgg("krill_spawn_egg", DwurdySharksModEntities.KRILL);
   public static final DeferredItem<Item> KRILL_ITEM = REGISTRY.registerItem("krill_item", KrillItemItem::new);
   public static final DeferredItem<Item> WHALE_SHARK_SPAWN_EGG = spawnEgg("whale_shark_spawn_egg", DwurdySharksModEntities.WHALE_SHARK);
   public static final DeferredItem<Item> LAND_MINE_PRIMED = REGISTRY.registerItem(
      DwurdySharksModBlocks.LAND_MINE_PRIMED.getId().getPath(),
      properties -> new GeoBlockItem(DwurdySharksModBlocks.LAND_MINE_PRIMED.get(), properties.useBlockDescriptionPrefix(), "landmineprimed", "block/landminedefault")
   );
   public static final DeferredItem<Item> MAELSTROM = REGISTRY.registerItem("maelstrom", MaelstromItem::new);
   public static final DeferredItem<Item> MAELSTROM_BOW = REGISTRY.registerItem("maelstrom_bow", MaelstromBowItem::new);
   public static final DeferredItem<Item> PILOT_FISH_SPAWN_EGG = spawnEgg("pilot_fish_spawn_egg", DwurdySharksModEntities.PILOT_FISH);
   public static final DeferredItem<Item> RAW_PILOT_FISH = REGISTRY.registerItem("raw_pilot_fish", RawPilotFishItem::new);
   public static final DeferredItem<Item> PILOT_FISH_BUCKET = REGISTRY.registerItem("pilot_fish_bucket", properties -> new SharkBucketItem(DwurdySharksModEntities.PILOT_FISH, properties));
   public static final DeferredItem<Item> COOKED_PILOT_FISH = REGISTRY.registerItem("cooked_pilot_fish", CookedPilotFishItem::new);
   public static final DeferredItem<Item> KRILL_CAKE = REGISTRY.registerItem("krill_cake", KrillCakeItem::new);
   public static final DeferredItem<Item> KRILL_NOODLES = REGISTRY.registerItem("krill_noodles", KrillNoodlesItem::new);
   public static final DeferredItem<Item> GREATER_AXODILE_SPAWN_EGG = spawnEgg("greater_axodile_spawn_egg", DwurdySharksModEntities.GREATER_AXODILE);
   public static final DeferredItem<Item> KRILL_BUCKET = REGISTRY.registerItem("krill_bucket", KrillBucketItem::new);
   public static final DeferredItem<Item> EGG_CAPSULE = REGISTRY.registerItem("egg_capsule", EggCapsuleItem::new);
   public static final DeferredItem<Item> GREENLAND_SHARK_SPAWN_EGG = spawnEgg("greenland_shark_spawn_egg", DwurdySharksModEntities.GREENLAND_SHARK);
   public static final DeferredItem<Item> WHITETIP_SHARK_SPAWN_EGG = spawnEgg("whitetip_shark_spawn_egg", DwurdySharksModEntities.WHITETIP_SHARK);
   public static final DeferredItem<Item> MEGALODON_TOOTH = REGISTRY.registerItem("megalodon_tooth", MegalodonToothItem::new);
   public static final DeferredItem<Item> SHARK_TOOTH_CLUB = REGISTRY.registerItem("shark_tooth_club", SharkToothClubItem::new);
   public static final DeferredItem<Item> SPETUM = REGISTRY.registerItem("spetum", SpetumItem::new);
   public static final DeferredItem<Item> BARRACUDA_SPAWN_EGG = spawnEgg("barracuda_spawn_egg", DwurdySharksModEntities.BARRACUDA);
   public static final DeferredItem<Item> RAW_BARRACUDA = REGISTRY.registerItem("raw_barracuda", RawBarracudaItem::new);
   public static final DeferredItem<Item> BARRACUDA_BUCKET = REGISTRY.registerItem("barracuda_bucket", properties -> new SharkBucketItem(DwurdySharksModEntities.BARRACUDA, properties));
   public static final DeferredItem<Item> COOKED_BARRACUDA = REGISTRY.registerItem("cooked_barracuda", CookedBarracudaItem::new);

   private static <T extends Mob> DeferredItem<Item> spawnEgg(String name, Supplier<EntityType<T>> type) {
      return REGISTRY.registerItem(name, properties -> new SpawnEggItem(properties.spawnEgg(type.get())));
   }
}
