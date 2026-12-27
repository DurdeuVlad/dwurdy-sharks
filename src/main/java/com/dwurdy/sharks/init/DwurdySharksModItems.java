package com.dwurdy.sharks.init;

import com.dwurdy.sharks.block.AnimatedBlockItem;
import com.dwurdy.sharks.item.JaggedArmorItem;
import com.dwurdy.sharks.item.JaggedHelmetItem;
import com.dwurdy.sharks.item.MaelstromBowItem;
import com.dwurdy.sharks.item.MealItem;
import com.dwurdy.sharks.item.MutatedEggItem;
import com.dwurdy.sharks.item.SharkBucketItem;
import com.dwurdy.sharks.item.SharkToothClubItem;
import com.dwurdy.sharks.item.SpetumItem;
import com.dwurdy.sharks.item.SuckerItem;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class DwurdySharksModItems {
   public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, "dwurdysharks");
   public static final RegistryObject<Item> GREATWHITESHARK_SPAWN_EGG = spawnEgg("greatwhiteshark_spawn_egg", DwurdySharksModEntities.GREATWHITESHARK, 0x6C7B8A, 0xD0D9E7);
   public static final RegistryObject<Item> SHARK_FIN_SOUP = meal("shark_fin_soup", 10, 2.5F, new Item.Properties().rarity(Rarity.RARE), UseAnim.EAT, Items.BOWL, () -> new MobEffectInstance(MobEffects.CONDUIT_POWER, 18000));
   public static final RegistryObject<Item> NURSE_SHARK_SPAWN_EGG = spawnEgg("nurse_shark_spawn_egg", DwurdySharksModEntities.NURSE_SHARK, 0x897E6D, 0xE7E1D5);
   public static final RegistryObject<Item> FISH_BUCKET = meal("fish_bucket", 4, 0.4F, new Item.Properties(), UseAnim.EAT, Items.BUCKET, null);
   public static final RegistryObject<Item> REMORA_SPAWN_EGG = spawnEgg("remora_spawn_egg", DwurdySharksModEntities.REMORA, 0x272B3C, 0x8DA0B3);
   public static final RegistryObject<Item> SHARK_TOOTH = simple("shark_tooth");
   public static final RegistryObject<Item> REMORA_BUCKET = REGISTRY.register("remora_bucket", () -> new SharkBucketItem(DwurdySharksModEntities.REMORA));
   public static final RegistryObject<Item> SUCKER = REGISTRY.register("sucker", () -> new SuckerItem(new Item.Properties()));
   public static final RegistryObject<Item> LAND_MINE = block(DwurdySharksModBlocks.LAND_MINE, "landmine", "landminedefault");
   public static final RegistryObject<Item> TIGER_SHARK_SPAWN_EGG = spawnEgg("tiger_shark_spawn_egg", DwurdySharksModEntities.TIGER_SHARK, 0x6A5946, 0xCDC3B1);
   public static final RegistryObject<Item> DENT = simple("dent");
   public static final RegistryObject<Item> FISH_BROTH = meal("fish_broth", 7, 1.0F, new Item.Properties().craftRemainder(Items.BUCKET), UseAnim.DRINK, Items.BUCKET, null);
   public static final RegistryObject<Item> AXODILE_SPAWN_EGG = spawnEgg("axodile_spawn_egg", DwurdySharksModEntities.AXODILE, 0x435E91, 0xADAD87);
   public static final RegistryObject<Item> AXOLEATHER = simple("axoleather");
   public static final RegistryObject<Item> AXOSCUTE = simple("axoscute");
   public static final RegistryObject<Item> JAGGED_HELMET = REGISTRY.register("jagged_helmet", () -> new JaggedHelmetItem(new Item.Properties()));
   public static final RegistryObject<Item> JAGGED_CHESTPLATE = jagged("jagged_chestplate", ArmorItem.Type.CHESTPLATE);
   public static final RegistryObject<Item> JAGGED_LEGGINGS = jagged("jagged_leggings", ArmorItem.Type.LEGGINGS);
   public static final RegistryObject<Item> JAGGED_BOOTS = jagged("jagged_boots", ArmorItem.Type.BOOTS);
   public static final RegistryObject<Item> STARCH = simple("starch");
   public static final RegistryObject<Item> CELLOPHANE_NOODLES = food("cellophane_noodles", 3, 0.3F);
   public static final RegistryObject<Item> BLUE_SHARK_SPAWN_EGG = spawnEgg("blue_shark_spawn_egg", DwurdySharksModEntities.BLUE_SHARK, 0x5996C9, 0xBFDBE8);
   public static final RegistryObject<Item> BONNETHEAD_SHARK_SPAWN_EGG = spawnEgg("bonnethead_shark_spawn_egg", DwurdySharksModEntities.BONNETHEAD_SHARK, 0xA5A5A5, 0xFFFFFF);
   public static final RegistryObject<Item> MAKO_SHARK_SPAWN_EGG = spawnEgg("mako_shark_spawn_egg", DwurdySharksModEntities.MAKO_SHARK, 0x6179A2, 0xF7F6FA);
   public static final RegistryObject<Item> BONNETHEAD_SHARK_BUCKET = REGISTRY.register("bonnethead_shark_bucket", () -> new SharkBucketItem(DwurdySharksModEntities.BONNETHEAD_SHARK));
   public static final RegistryObject<Item> COOKIECUTTER_SHARK_SPAWN_EGG = spawnEgg("cookiecutter_shark_spawn_egg", DwurdySharksModEntities.COOKIECUTTER_SHARK, 0x5C4A39, 0x9F8575);
   public static final RegistryObject<Item> COOKIECUTTER_SHARK_BUCKET = REGISTRY.register("cookiecutter_shark_bucket", () -> new SharkBucketItem(DwurdySharksModEntities.COOKIECUTTER_SHARK));
   public static final RegistryObject<Item> BLACKTIP_REEF_SHARK_SPAWN_EGG = spawnEgg("blacktip_reef_shark_spawn_egg", DwurdySharksModEntities.BLACKTIP_REEF_SHARK, 0x92989B, 0x3C3F40);
   public static final RegistryObject<Item> BLACKTIP_REEF_SHARK_BUCKET = REGISTRY.register("blacktip_reef_shark_bucket", () -> new SharkBucketItem(DwurdySharksModEntities.BLACKTIP_REEF_SHARK));
   public static final RegistryObject<Item> COOKIECUTTER_SHARK_LIVE = simple("cookiecutter_shark_live", new Item.Properties().stacksTo(1));
   public static final RegistryObject<Item> BASKING_SHARK_SPAWN_EGG = spawnEgg("basking_shark_spawn_egg", DwurdySharksModEntities.BASKING_SHARK, 0x6B6865, 0x9B9B9A);
   public static final RegistryObject<Item> BULL_SHARK_SPAWN_EGG = spawnEgg("bull_shark_spawn_egg", DwurdySharksModEntities.BULL_SHARK, 0x75809B, 0xDBDBDB);
   public static final RegistryObject<Item> SHARK_PLUSH_BLOCK = block(DwurdySharksModBlocks.SHARK_PLUSH_BLOCK, "blahaj", "blahaj");
   public static final RegistryObject<Item> MEGALODON_SPAWN_EGG = spawnEgg("megalodon_spawn_egg", DwurdySharksModEntities.MEGALODON, 0x4C535C, 0xBBBBB8);
   public static final RegistryObject<Item> LAND_SHARK_SPAWN_EGG = spawnEgg("land_shark_spawn_egg", DwurdySharksModEntities.LAND_SHARK, 0x5972A1, 0x979FAF);
   public static final RegistryObject<Item> MUTATED_EGG = REGISTRY.register("mutated_egg", () -> new MutatedEggItem());
   public static final RegistryObject<Item> LEMON_SHARK_SPAWN_EGG = spawnEgg("lemon_shark_spawn_egg", DwurdySharksModEntities.LEMON_SHARK, 0xC0A860, 0xFDF5D3);
   public static final RegistryObject<Item> SHARK_FIN = simple("shark_fin");
   public static final RegistryObject<Item> THALASSOGER_SPAWN_EGG = spawnEgg("thalassoger_spawn_egg", DwurdySharksModEntities.THALASSOGER, 0x959B9B, 0x3C5F97);
   public static final RegistryObject<Item> SOUP_SHARKFIN = meal("soup_sharkfin", 3, 2.5F, new Item.Properties().rarity(Rarity.RARE), UseAnim.EAT, Items.BOWL, () -> new MobEffectInstance(MobEffects.DARKNESS, 1200));
   public static final RegistryObject<Item> KRILL_SPAWN_EGG = spawnEgg("krill_spawn_egg", DwurdySharksModEntities.KRILL, 0xDE814E, 0x794F38);
   public static final RegistryObject<Item> KRILL_ITEM = simple("krill_item");
   public static final RegistryObject<Item> WHALE_SHARK_SPAWN_EGG = spawnEgg("whale_shark_spawn_egg", DwurdySharksModEntities.WHALE_SHARK, 0x3D4351, 0xB0D0DD);
   public static final RegistryObject<Item> LAND_MINE_PRIMED = block(DwurdySharksModBlocks.LAND_MINE_PRIMED, "landmineprimed", "landminedefault");
   public static final RegistryObject<Item> MAELSTROM = simple("maelstrom", new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
   public static final RegistryObject<Item> MAELSTROM_BOW = REGISTRY.register("maelstrom_bow", () -> new MaelstromBowItem());
   public static final RegistryObject<Item> PILOT_FISH_SPAWN_EGG = spawnEgg("pilot_fish_spawn_egg", DwurdySharksModEntities.PILOT_FISH, 0xAEC9D9, 0x303638);
   public static final RegistryObject<Item> RAW_PILOT_FISH = food("raw_pilot_fish", 1, 0.2F);
   public static final RegistryObject<Item> PILOT_FISH_BUCKET = REGISTRY.register("pilot_fish_bucket", () -> new SharkBucketItem(DwurdySharksModEntities.PILOT_FISH));
   public static final RegistryObject<Item> COOKED_PILOT_FISH = food("cooked_pilot_fish", 4, 1.5F);
   public static final RegistryObject<Item> KRILL_CAKE = food("krill_cake", 5, 2.4F);
   public static final RegistryObject<Item> KRILL_NOODLES = meal("krill_noodles", 8, 1.5F, new Item.Properties(), UseAnim.EAT, Items.BOWL, null);
   public static final RegistryObject<Item> GREATER_AXODILE_SPAWN_EGG = spawnEgg("greater_axodile_spawn_egg", DwurdySharksModEntities.GREATER_AXODILE, 0x336590, 0xDDD9D3);
   public static final RegistryObject<Item> KRILL_BUCKET = simple("krill_bucket", new Item.Properties().stacksTo(1));
   public static final RegistryObject<Item> EGG_CAPSULE = simple("egg_capsule", new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
   public static final RegistryObject<Item> GREENLAND_SHARK_SPAWN_EGG = spawnEgg("greenland_shark_spawn_egg", DwurdySharksModEntities.GREENLAND_SHARK, 0x474746, 0x6B6865);
   public static final RegistryObject<Item> WHITETIP_SHARK_SPAWN_EGG = spawnEgg("whitetip_shark_spawn_egg", DwurdySharksModEntities.WHITETIP_SHARK, 0x696461, 0xE7E4E4);
   public static final RegistryObject<Item> MEGALODON_TOOTH = simple("megalodon_tooth", new Item.Properties().rarity(Rarity.RARE));
   public static final RegistryObject<Item> SHARK_TOOTH_CLUB = REGISTRY.register("shark_tooth_club", () -> new SharkToothClubItem());
   public static final RegistryObject<Item> SPETUM = REGISTRY.register("spetum", () -> new SpetumItem());
   public static final RegistryObject<Item> BARRACUDA_SPAWN_EGG = spawnEgg("barracuda_spawn_egg", DwurdySharksModEntities.BARRACUDA, 0xBBCDDB, 0x49788A);
   public static final RegistryObject<Item> RAW_BARRACUDA = food("raw_barracuda", 2, 0.2F);
   public static final RegistryObject<Item> BARRACUDA_BUCKET = REGISTRY.register("barracuda_bucket", () -> new SharkBucketItem(DwurdySharksModEntities.BARRACUDA));
   public static final RegistryObject<Item> COOKED_BARRACUDA = food("cooked_barracuda", 6, 1.5F);

   public static final RegistryObject<Item> ANGELSHARK_SPAWN_EGG = spawnEgg("angelshark_spawn_egg", DwurdySharksModEntities.ANGELSHARK, 0xD2BC84, 0x9F885B);
   public static final RegistryObject<Item> GOBLIN_SHARK_SPAWN_EGG = spawnEgg("goblin_shark_spawn_egg", DwurdySharksModEntities.GOBLIN_SHARK, 0xC5A8AD, 0x9B7C81);
   public static final RegistryObject<Item> LEOPARD_SHARK_SPAWN_EGG = spawnEgg("leopard_shark_spawn_egg", DwurdySharksModEntities.LEOPARD_SHARK, 0x998E7E, 0x655E53);
   public static final RegistryObject<Item> SAWSHARK_SPAWN_EGG = spawnEgg("sawshark_spawn_egg", DwurdySharksModEntities.SAWSHARK, 0x83806B, 0xEFE3D7);
   public static final RegistryObject<Item> MEGAMOUTH_SHARK_SPAWN_EGG = spawnEgg("megamouth_shark_spawn_egg", DwurdySharksModEntities.MEGAMOUTH_SHARK, 0x3E3A41, 0x9B999D);
   public static final RegistryObject<Item> THRESHER_SHARK_SPAWN_EGG = spawnEgg("thresher_shark_spawn_egg", DwurdySharksModEntities.THRESHER_SHARK, 0x38617B, 0xA6B7C2);
   public static final RegistryObject<Item> SEA_LION_SPAWN_EGG = spawnEgg("sea_lion_spawn_egg", DwurdySharksModEntities.SEA_LION, 0x584946, 0x3A3433);
   public static final RegistryObject<Item> SARDINE_SPAWN_EGG = spawnEgg("sardine_spawn_egg", DwurdySharksModEntities.SARDINE, 0xB4BCD1, 0x66708C);
   public static final RegistryObject<Item> SHOAL_SPAWN_EGG = spawnEgg("shoal_spawn_egg", DwurdySharksModEntities.SHOAL, 0x6F8FB0, 0xD5E3EE);
   public static final RegistryObject<Item> SHARK_MINION_SPAWN_EGG = spawnEgg("shark_minion_spawn_egg", DwurdySharksModEntities.SHARK_MINION, 0x979FAF, 0x5972A1);
   public static final RegistryObject<Item> RAW_SARDINE = food("raw_sardine", 1, 0.1F);
   public static final RegistryObject<Item> COOKED_SARDINE = food("cooked_sardine", 3, 1.0F);
   public static final RegistryObject<Item> SARDINE_BUCKET = REGISTRY.register("sardine_bucket", () -> new SharkBucketItem(DwurdySharksModEntities.SARDINE));
   public static final RegistryObject<Item> LEOPARD_SHARK_BUCKET = REGISTRY.register("leopard_shark_bucket", () -> new SharkBucketItem(DwurdySharksModEntities.LEOPARD_SHARK));
   public static final RegistryObject<Item> LEOPARD_SHARK_BUCKET_TAMED = REGISTRY.register("leopard_shark_bucket_tamed", () -> new SharkBucketItem(DwurdySharksModEntities.LEOPARD_SHARK));
   public static final RegistryObject<Item> SAWSHARK_BUCKET = REGISTRY.register("sawshark_bucket", () -> new SharkBucketItem(DwurdySharksModEntities.SAWSHARK));

   private DwurdySharksModItems() {
   }

   private static RegistryObject<Item> spawnEgg(String name, Supplier<? extends EntityType<? extends Mob>> type, int background, int spots) {
      return REGISTRY.register(name, () -> new ForgeSpawnEggItem(type, background, spots, new Item.Properties()));
   }

   private static RegistryObject<Item> simple(String name) {
      return simple(name, new Item.Properties());
   }

   private static RegistryObject<Item> simple(String name, Item.Properties properties) {
      return REGISTRY.register(name, () -> new Item(properties));
   }

   private static RegistryObject<Item> food(String name, int nutrition, float saturation) {
      return meal(name, nutrition, saturation, new Item.Properties(), UseAnim.EAT, null, null);
   }

   /** @param container what is left in the hand; such a meal does not stack */
   private static RegistryObject<Item> meal(String name, int nutrition, float saturation, Item.Properties properties, UseAnim animation,
      @Nullable Item container, @Nullable Supplier<MobEffectInstance> effect) {
      FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation);
      if (container == Items.BUCKET) {
         // What comes in a bucket is raw fish or broth of it, which tame wolves eat as well.
         food.meat();
      }
      properties.stacksTo(container == null ? Item.MAX_STACK_SIZE : 1).food(food.build());
      return REGISTRY.register(name, () -> new MealItem(properties, animation, container, effect));
   }

   private static RegistryObject<Item> jagged(String name, ArmorItem.Type type) {
      return REGISTRY.register(name, () -> new JaggedArmorItem(type, new Item.Properties()));
   }

   private static RegistryObject<Item> block(RegistryObject<Block> block, String model, String texture) {
      return REGISTRY.register(block.getId().getPath(), () -> new AnimatedBlockItem(block.get(), new Item.Properties(), model, texture));
   }
}
