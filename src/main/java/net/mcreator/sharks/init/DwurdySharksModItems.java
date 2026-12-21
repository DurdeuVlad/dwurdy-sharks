package net.mcreator.sharks.init;

import net.mcreator.sharks.block.display.LandMineDisplayItem;
import net.mcreator.sharks.block.display.LandMinePrimedDisplayItem;
import net.mcreator.sharks.block.display.SharkPlushieDisplayItem;
import net.mcreator.sharks.item.AxoleatherItem;
import net.mcreator.sharks.item.AxoscuteItem;
import net.mcreator.sharks.item.BarracudaBucketItem;
import net.mcreator.sharks.item.BlacktipReefSharkBucketItem;
import net.mcreator.sharks.item.BonnetheadBucketItem;
import net.mcreator.sharks.item.CellophaneNoodlesItem;
import net.mcreator.sharks.item.CookedBarracudaItem;
import net.mcreator.sharks.item.CookedPilotFishItem;
import net.mcreator.sharks.item.CookiecutterSharkBucketItem;
import net.mcreator.sharks.item.CookiecutterSharkLiveItem;
import net.mcreator.sharks.item.DentItem;
import net.mcreator.sharks.item.EggCapsuleItem;
import net.mcreator.sharks.item.FishBrothItem;
import net.mcreator.sharks.item.JaggedItem;
import net.mcreator.sharks.item.KrillBucketItem;
import net.mcreator.sharks.item.KrillCakeItem;
import net.mcreator.sharks.item.KrillItemItem;
import net.mcreator.sharks.item.KrillNoodlesItem;
import net.mcreator.sharks.item.MaelstromBowItem;
import net.mcreator.sharks.item.MaelstromItem;
import net.mcreator.sharks.item.MegalodonToothItem;
import net.mcreator.sharks.item.MutatedEggItem;
import net.mcreator.sharks.item.PilotFishBucketItem;
import net.mcreator.sharks.item.RawBarracudaItem;
import net.mcreator.sharks.item.RawPilotFishItem;
import net.mcreator.sharks.item.RemoraBucketItem;
import net.mcreator.sharks.item.SharkFinItem;
import net.mcreator.sharks.item.SharkFinSoupItem;
import net.mcreator.sharks.item.SharkMealItem;
import net.mcreator.sharks.item.SharkToothClubItem;
import net.mcreator.sharks.item.SharkToothItem;
import net.mcreator.sharks.item.SoupSharkfinItem;
import net.mcreator.sharks.item.SpetumItem;
import net.mcreator.sharks.item.StarchItem;
import net.mcreator.sharks.item.SuckerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;


public class DwurdySharksModItems {
   public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, "dwurdysharks");
   public static final RegistryObject<Item> GREATWHITESHARK_SPAWN_EGG = REGISTRY.register(
      "greatwhiteshark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.GREATWHITESHARK, -9667702, -3089945, new Properties())
   );
   public static final RegistryObject<Item> SHARK_FIN_SOUP = REGISTRY.register("shark_fin_soup", SharkFinSoupItem::new);
   public static final RegistryObject<Item> NURSE_SHARK_SPAWN_EGG = REGISTRY.register(
      "nurse_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.NURSE_SHARK, -7766419, -1580587, new Properties())
   );
   public static final RegistryObject<Item> FISH_BUCKET = REGISTRY.register("fish_bucket", SharkMealItem::new);
   public static final RegistryObject<Item> REMORA_SPAWN_EGG = REGISTRY.register(
      "remora_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.REMORA, -14210244, -7495501, new Properties())
   );
   public static final RegistryObject<Item> SHARK_TOOTH = REGISTRY.register("shark_tooth", SharkToothItem::new);
   public static final RegistryObject<Item> REMORA_BUCKET = REGISTRY.register("remora_bucket", RemoraBucketItem::new);
   public static final RegistryObject<Item> SUCKER = REGISTRY.register("sucker", SuckerItem::new);
   public static final RegistryObject<Item> LAND_MINE = REGISTRY.register(
      "land_mine", () -> new LandMineDisplayItem((Block)DwurdySharksModBlocks.LAND_MINE.get(), new Properties())
   );
   public static final RegistryObject<Item> TIGER_SHARK_SPAWN_EGG = REGISTRY.register(
      "tiger_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.TIGER_SHARK, -9807546, -3292239, new Properties())
   );
   public static final RegistryObject<Item> DENT = REGISTRY.register("dent", DentItem::new);
   public static final RegistryObject<Item> FISH_BROTH = REGISTRY.register("fish_broth", FishBrothItem::new);
   public static final RegistryObject<Item> AXODILE_SPAWN_EGG = REGISTRY.register(
      "axodile_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.AXODILE, -12362095, -5395065, new Properties())
   );
   public static final RegistryObject<Item> AXOLEATHER = REGISTRY.register("axoleather", AxoleatherItem::new);
   public static final RegistryObject<Item> AXOSCUTE = REGISTRY.register("axoscute", AxoscuteItem::new);
   public static final RegistryObject<Item> JAGGED_HELMET = REGISTRY.register("jagged_helmet", JaggedItem.Helmet::new);
   public static final RegistryObject<Item> JAGGED_CHESTPLATE = REGISTRY.register("jagged_chestplate", JaggedItem.Chestplate::new);
   public static final RegistryObject<Item> JAGGED_LEGGINGS = REGISTRY.register("jagged_leggings", JaggedItem.Leggings::new);
   public static final RegistryObject<Item> JAGGED_BOOTS = REGISTRY.register("jagged_boots", JaggedItem.Boots::new);
   public static final RegistryObject<Item> STARCH = REGISTRY.register("starch", StarchItem::new);
   public static final RegistryObject<Item> CELLOPHANE_NOODLES = REGISTRY.register("cellophane_noodles", CellophaneNoodlesItem::new);
   public static final RegistryObject<Item> BLUE_SHARK_SPAWN_EGG = REGISTRY.register(
      "blue_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.BLUE_SHARK, -10905911, -4203544, new Properties())
   );
   public static final RegistryObject<Item> BONNETHEAD_SHARK_SPAWN_EGG = REGISTRY.register(
      "bonnethead_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.BONNETHEAD_SHARK, -5921371, -1, new Properties())
   );
   public static final RegistryObject<Item> MAKO_SHARK_SPAWN_EGG = REGISTRY.register(
      "mako_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.MAKO_SHARK, -10389086, -526598, new Properties())
   );
   public static final RegistryObject<Item> BONNETHEAD_SHARK_BUCKET = REGISTRY.register("bonnethead_shark_bucket", BonnetheadBucketItem::new);
   public static final RegistryObject<Item> COOKIECUTTER_SHARK_SPAWN_EGG = REGISTRY.register(
      "cookiecutter_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.COOKIECUTTER_SHARK, -10728903, -6322827, new Properties())
   );
   public static final RegistryObject<Item> COOKIECUTTER_SHARK_BUCKET = REGISTRY.register("cookiecutter_shark_bucket", CookiecutterSharkBucketItem::new);
   public static final RegistryObject<Item> BLACKTIP_REEF_SHARK_SPAWN_EGG = REGISTRY.register(
      "blacktip_reef_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.BLACKTIP_REEF_SHARK, -7169893, -12828864, new Properties())
   );
   public static final RegistryObject<Item> BLACKTIP_REEF_SHARK_BUCKET = REGISTRY.register("blacktip_reef_shark_bucket", BlacktipReefSharkBucketItem::new);
   public static final RegistryObject<Item> COOKIECUTTER_SHARK_LIVE = REGISTRY.register("cookiecutter_shark_live", CookiecutterSharkLiveItem::new);
   public static final RegistryObject<Item> BASKING_SHARK_SPAWN_EGG = REGISTRY.register(
      "basking_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.BASKING_SHARK, -9738139, -6579302, new Properties())
   );
   public static final RegistryObject<Item> BULL_SHARK_SPAWN_EGG = REGISTRY.register(
      "bull_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.BULL_SHARK, -9076581, -2368549, new Properties())
   );
   public static final RegistryObject<Item> SHARK_PLUSH_BLOCK = REGISTRY.register(
      "shark_plush_block",
      () -> new SharkPlushieDisplayItem((Block)DwurdySharksModBlocks.SHARK_PLUSH_BLOCK.get(), new Properties())
   );
   public static final RegistryObject<Item> MEGALODON_SPAWN_EGG = REGISTRY.register(
      "megalodon_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.MEGALODON, -11775140, -4473928, new Properties())
   );
   public static final RegistryObject<Item> LAND_SHARK_SPAWN_EGG = REGISTRY.register(
      "land_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.LAND_SHARK, -10915167, -6840401, new Properties())
   );
   public static final RegistryObject<Item> MUTATED_EGG = REGISTRY.register("mutated_egg", MutatedEggItem::new);
   public static final RegistryObject<Item> LEMON_SHARK_SPAWN_EGG = REGISTRY.register(
      "lemon_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.LEMON_SHARK, -4151200, -133677, new Properties())
   );
   public static final RegistryObject<Item> SHARK_FIN = REGISTRY.register("shark_fin", SharkFinItem::new);
   public static final RegistryObject<Item> THALASSOGER_SPAWN_EGG = REGISTRY.register(
      "thalassoger_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.THALASSOGER, -6972517, -12820585, new Properties())
   );
   public static final RegistryObject<Item> SOUP_SHARKFIN = REGISTRY.register("soup_sharkfin", SoupSharkfinItem::new);
   public static final RegistryObject<Item> KRILL_SPAWN_EGG = REGISTRY.register(
      "krill_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.KRILL, -2195122, -8827080, new Properties())
   );
   public static final RegistryObject<Item> KRILL_ITEM = REGISTRY.register("krill_item", KrillItemItem::new);
   public static final RegistryObject<Item> WHALE_SHARK_SPAWN_EGG = REGISTRY.register(
      "whale_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.WHALE_SHARK, -12762287, -5189411, new Properties())
   );
   public static final RegistryObject<Item> LAND_MINE_PRIMED = REGISTRY.register(
      "land_mine_primed",
      () -> new LandMinePrimedDisplayItem((Block)DwurdySharksModBlocks.LAND_MINE_PRIMED.get(), new Properties())
   );
   public static final RegistryObject<Item> MAELSTROM = REGISTRY.register("maelstrom", MaelstromItem::new);
   public static final RegistryObject<Item> MAELSTROM_BOW = REGISTRY.register("maelstrom_bow", MaelstromBowItem::new);
   public static final RegistryObject<Item> PILOT_FISH_SPAWN_EGG = REGISTRY.register(
      "pilot_fish_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.PILOT_FISH, -5322279, -13617608, new Properties())
   );
   public static final RegistryObject<Item> RAW_PILOT_FISH = REGISTRY.register("raw_pilot_fish", RawPilotFishItem::new);
   public static final RegistryObject<Item> PILOT_FISH_BUCKET = REGISTRY.register("pilot_fish_bucket", PilotFishBucketItem::new);
   public static final RegistryObject<Item> COOKED_PILOT_FISH = REGISTRY.register("cooked_pilot_fish", CookedPilotFishItem::new);
   public static final RegistryObject<Item> KRILL_CAKE = REGISTRY.register("krill_cake", KrillCakeItem::new);
   public static final RegistryObject<Item> KRILL_NOODLES = REGISTRY.register("krill_noodles", KrillNoodlesItem::new);
   public static final RegistryObject<Item> GREATER_AXODILE_SPAWN_EGG = REGISTRY.register(
      "greater_axodile_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.GREATER_AXODILE, -13408880, -2237997, new Properties())
   );
   public static final RegistryObject<Item> KRILL_BUCKET = REGISTRY.register("krill_bucket", KrillBucketItem::new);
   public static final RegistryObject<Item> EGG_CAPSULE = REGISTRY.register("egg_capsule", EggCapsuleItem::new);
   public static final RegistryObject<Item> GREENLAND_SHARK_SPAWN_EGG = REGISTRY.register(
      "greenland_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.GREENLAND_SHARK, -12105914, -9738139, new Properties())
   );
   public static final RegistryObject<Item> WHITETIP_SHARK_SPAWN_EGG = REGISTRY.register(
      "whitetip_shark_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.WHITETIP_SHARK, -9870239, -1579804, new Properties())
   );
   public static final RegistryObject<Item> MEGALODON_TOOTH = REGISTRY.register("megalodon_tooth", MegalodonToothItem::new);
   public static final RegistryObject<Item> SHARK_TOOTH_CLUB = REGISTRY.register("shark_tooth_club", SharkToothClubItem::new);
   public static final RegistryObject<Item> SPETUM = REGISTRY.register("spetum", SpetumItem::new);
   public static final RegistryObject<Item> BARRACUDA_SPAWN_EGG = REGISTRY.register(
      "barracuda_spawn_egg", () -> new ForgeSpawnEggItem(DwurdySharksModEntities.BARRACUDA, -4469285, -11962230, new Properties())
   );
   public static final RegistryObject<Item> RAW_BARRACUDA = REGISTRY.register("raw_barracuda", RawBarracudaItem::new);
   public static final RegistryObject<Item> BARRACUDA_BUCKET = REGISTRY.register("barracuda_bucket", BarracudaBucketItem::new);
   public static final RegistryObject<Item> COOKED_BARRACUDA = REGISTRY.register("cooked_barracuda", CookedBarracudaItem::new);
}
