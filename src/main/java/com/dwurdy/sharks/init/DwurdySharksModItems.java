package com.dwurdy.sharks.init;

import com.dwurdy.sharks.block.AnimatedBlockItem;
import com.dwurdy.sharks.item.JaggedHelmetItem;
import com.dwurdy.sharks.item.MaelstromBowItem;
import com.dwurdy.sharks.item.MealItem;
import com.dwurdy.sharks.item.MutatedEggItem;
import com.dwurdy.sharks.item.SharkBucketItem;
import com.dwurdy.sharks.item.SharkToothClubItem;
import com.dwurdy.sharks.item.SpetumItem;
import com.dwurdy.sharks.item.SuckerItem;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DwurdySharksModItems {
   public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems("dwurdysharks");
   public static final DeferredItem<Item> GREATWHITESHARK_SPAWN_EGG = spawnEgg("greatwhiteshark_spawn_egg", DwurdySharksModEntities.GREATWHITESHARK);
   public static final DeferredItem<Item> SHARK_FIN_SOUP = meal("shark_fin_soup", 10, 2.5F, properties -> properties.rarity(Rarity.RARE), Consumables.DEFAULT_FOOD, Items.BOWL, () -> new MobEffectInstance(MobEffects.CONDUIT_POWER, 18000));
   public static final DeferredItem<Item> NURSE_SHARK_SPAWN_EGG = spawnEgg("nurse_shark_spawn_egg", DwurdySharksModEntities.NURSE_SHARK);
   public static final DeferredItem<Item> FISH_BUCKET = meal("fish_bucket", 4, 0.4F, properties -> properties, Consumables.DEFAULT_FOOD, Items.BUCKET, null);
   public static final DeferredItem<Item> REMORA_SPAWN_EGG = spawnEgg("remora_spawn_egg", DwurdySharksModEntities.REMORA);
   public static final DeferredItem<Item> SHARK_TOOTH = REGISTRY.registerSimpleItem("shark_tooth");
   public static final DeferredItem<Item> REMORA_BUCKET = bucket("remora_bucket", DwurdySharksModEntities.REMORA);
   public static final DeferredItem<Item> SUCKER = REGISTRY.registerItem("sucker", SuckerItem::new);
   public static final DeferredItem<Item> LAND_MINE = block(DwurdySharksModBlocks.LAND_MINE, "landmine", "landminedefault");
   public static final DeferredItem<Item> TIGER_SHARK_SPAWN_EGG = spawnEgg("tiger_shark_spawn_egg", DwurdySharksModEntities.TIGER_SHARK);
   public static final DeferredItem<Item> DENT = REGISTRY.registerSimpleItem("dent");
   public static final DeferredItem<Item> FISH_BROTH = meal("fish_broth", 7, 1.0F, properties -> properties.craftRemainder(Items.BUCKET), Consumables.DEFAULT_DRINK, Items.BUCKET, null);
   public static final DeferredItem<Item> AXODILE_SPAWN_EGG = spawnEgg("axodile_spawn_egg", DwurdySharksModEntities.AXODILE);
   public static final DeferredItem<Item> AXOLEATHER = REGISTRY.registerSimpleItem("axoleather");
   public static final DeferredItem<Item> AXOSCUTE = REGISTRY.registerSimpleItem("axoscute");
   public static final DeferredItem<Item> JAGGED_HELMET = REGISTRY.registerItem("jagged_helmet", properties -> new JaggedHelmetItem(armor(properties, ArmorType.HELMET)));
   public static final DeferredItem<Item> JAGGED_CHESTPLATE = jagged("jagged_chestplate", ArmorType.CHESTPLATE);
   public static final DeferredItem<Item> JAGGED_LEGGINGS = jagged("jagged_leggings", ArmorType.LEGGINGS);
   public static final DeferredItem<Item> JAGGED_BOOTS = jagged("jagged_boots", ArmorType.BOOTS);
   public static final DeferredItem<Item> STARCH = REGISTRY.registerSimpleItem("starch");
   public static final DeferredItem<Item> CELLOPHANE_NOODLES = food("cellophane_noodles", 3, 0.3F);
   public static final DeferredItem<Item> BLUE_SHARK_SPAWN_EGG = spawnEgg("blue_shark_spawn_egg", DwurdySharksModEntities.BLUE_SHARK);
   public static final DeferredItem<Item> BONNETHEAD_SHARK_SPAWN_EGG = spawnEgg("bonnethead_shark_spawn_egg", DwurdySharksModEntities.BONNETHEAD_SHARK);
   public static final DeferredItem<Item> MAKO_SHARK_SPAWN_EGG = spawnEgg("mako_shark_spawn_egg", DwurdySharksModEntities.MAKO_SHARK);
   public static final DeferredItem<Item> BONNETHEAD_SHARK_BUCKET = bucket("bonnethead_shark_bucket", DwurdySharksModEntities.BONNETHEAD_SHARK);
   public static final DeferredItem<Item> COOKIECUTTER_SHARK_SPAWN_EGG = spawnEgg("cookiecutter_shark_spawn_egg", DwurdySharksModEntities.COOKIECUTTER_SHARK);
   public static final DeferredItem<Item> COOKIECUTTER_SHARK_BUCKET = bucket("cookiecutter_shark_bucket", DwurdySharksModEntities.COOKIECUTTER_SHARK);
   public static final DeferredItem<Item> BLACKTIP_REEF_SHARK_SPAWN_EGG = spawnEgg("blacktip_reef_shark_spawn_egg", DwurdySharksModEntities.BLACKTIP_REEF_SHARK);
   public static final DeferredItem<Item> BLACKTIP_REEF_SHARK_BUCKET = bucket("blacktip_reef_shark_bucket", DwurdySharksModEntities.BLACKTIP_REEF_SHARK);
   public static final DeferredItem<Item> COOKIECUTTER_SHARK_LIVE = REGISTRY.registerSimpleItem("cookiecutter_shark_live", properties -> properties.stacksTo(1));
   public static final DeferredItem<Item> BASKING_SHARK_SPAWN_EGG = spawnEgg("basking_shark_spawn_egg", DwurdySharksModEntities.BASKING_SHARK);
   public static final DeferredItem<Item> BULL_SHARK_SPAWN_EGG = spawnEgg("bull_shark_spawn_egg", DwurdySharksModEntities.BULL_SHARK);
   public static final DeferredItem<Item> SHARK_PLUSH_BLOCK = block(DwurdySharksModBlocks.SHARK_PLUSH_BLOCK, "blahaj", "blahaj");
   public static final DeferredItem<Item> MEGALODON_SPAWN_EGG = spawnEgg("megalodon_spawn_egg", DwurdySharksModEntities.MEGALODON);
   public static final DeferredItem<Item> LAND_SHARK_SPAWN_EGG = spawnEgg("land_shark_spawn_egg", DwurdySharksModEntities.LAND_SHARK);
   public static final DeferredItem<Item> MUTATED_EGG = REGISTRY.registerItem("mutated_egg", MutatedEggItem::new);
   public static final DeferredItem<Item> LEMON_SHARK_SPAWN_EGG = spawnEgg("lemon_shark_spawn_egg", DwurdySharksModEntities.LEMON_SHARK);
   public static final DeferredItem<Item> SHARK_FIN = REGISTRY.registerSimpleItem("shark_fin");
   public static final DeferredItem<Item> THALASSOGER_SPAWN_EGG = spawnEgg("thalassoger_spawn_egg", DwurdySharksModEntities.THALASSOGER);
   public static final DeferredItem<Item> SOUP_SHARKFIN = meal("soup_sharkfin", 3, 2.5F, properties -> properties.rarity(Rarity.RARE), Consumables.DEFAULT_FOOD, Items.BOWL, () -> new MobEffectInstance(MobEffects.DARKNESS, 1200));
   public static final DeferredItem<Item> KRILL_SPAWN_EGG = spawnEgg("krill_spawn_egg", DwurdySharksModEntities.KRILL);
   public static final DeferredItem<Item> KRILL_ITEM = REGISTRY.registerSimpleItem("krill_item");
   public static final DeferredItem<Item> WHALE_SHARK_SPAWN_EGG = spawnEgg("whale_shark_spawn_egg", DwurdySharksModEntities.WHALE_SHARK);
   public static final DeferredItem<Item> LAND_MINE_PRIMED = block(DwurdySharksModBlocks.LAND_MINE_PRIMED, "landmineprimed", "landminedefault");
   public static final DeferredItem<Item> MAELSTROM = REGISTRY.registerSimpleItem("maelstrom", properties -> properties.stacksTo(1).rarity(Rarity.RARE));
   public static final DeferredItem<Item> MAELSTROM_BOW = REGISTRY.registerItem("maelstrom_bow", MaelstromBowItem::new);
   public static final DeferredItem<Item> PILOT_FISH_SPAWN_EGG = spawnEgg("pilot_fish_spawn_egg", DwurdySharksModEntities.PILOT_FISH);
   public static final DeferredItem<Item> RAW_PILOT_FISH = food("raw_pilot_fish", 1, 0.2F);
   public static final DeferredItem<Item> PILOT_FISH_BUCKET = bucket("pilot_fish_bucket", DwurdySharksModEntities.PILOT_FISH);
   public static final DeferredItem<Item> COOKED_PILOT_FISH = food("cooked_pilot_fish", 4, 1.5F);
   public static final DeferredItem<Item> KRILL_CAKE = food("krill_cake", 5, 2.4F);
   public static final DeferredItem<Item> KRILL_NOODLES = meal("krill_noodles", 8, 1.5F, properties -> properties, Consumables.DEFAULT_FOOD, Items.BOWL, null);
   public static final DeferredItem<Item> GREATER_AXODILE_SPAWN_EGG = spawnEgg("greater_axodile_spawn_egg", DwurdySharksModEntities.GREATER_AXODILE);
   public static final DeferredItem<Item> KRILL_BUCKET = REGISTRY.registerSimpleItem("krill_bucket", properties -> properties.stacksTo(1));
   public static final DeferredItem<Item> EGG_CAPSULE = REGISTRY.registerSimpleItem("egg_capsule", properties -> properties.stacksTo(1).fireResistant().rarity(Rarity.EPIC));
   public static final DeferredItem<Item> GREENLAND_SHARK_SPAWN_EGG = spawnEgg("greenland_shark_spawn_egg", DwurdySharksModEntities.GREENLAND_SHARK);
   public static final DeferredItem<Item> WHITETIP_SHARK_SPAWN_EGG = spawnEgg("whitetip_shark_spawn_egg", DwurdySharksModEntities.WHITETIP_SHARK);
   public static final DeferredItem<Item> MEGALODON_TOOTH = REGISTRY.registerSimpleItem("megalodon_tooth", properties -> properties.rarity(Rarity.RARE));
   public static final DeferredItem<Item> SHARK_TOOTH_CLUB = REGISTRY.registerItem("shark_tooth_club", SharkToothClubItem::new);
   public static final DeferredItem<Item> SPETUM = REGISTRY.registerItem("spetum", SpetumItem::new);
   public static final DeferredItem<Item> BARRACUDA_SPAWN_EGG = spawnEgg("barracuda_spawn_egg", DwurdySharksModEntities.BARRACUDA);
   public static final DeferredItem<Item> RAW_BARRACUDA = food("raw_barracuda", 2, 0.2F);
   public static final DeferredItem<Item> BARRACUDA_BUCKET = bucket("barracuda_bucket", DwurdySharksModEntities.BARRACUDA);
   public static final DeferredItem<Item> COOKED_BARRACUDA = food("cooked_barracuda", 6, 1.5F);

   public static final DeferredItem<Item> ANGELSHARK_SPAWN_EGG = spawnEgg("angelshark_spawn_egg", DwurdySharksModEntities.ANGELSHARK);
   public static final DeferredItem<Item> GOBLIN_SHARK_SPAWN_EGG = spawnEgg("goblin_shark_spawn_egg", DwurdySharksModEntities.GOBLIN_SHARK);
   public static final DeferredItem<Item> LEOPARD_SHARK_SPAWN_EGG = spawnEgg("leopard_shark_spawn_egg", DwurdySharksModEntities.LEOPARD_SHARK);
   public static final DeferredItem<Item> SAWSHARK_SPAWN_EGG = spawnEgg("sawshark_spawn_egg", DwurdySharksModEntities.SAWSHARK);
   public static final DeferredItem<Item> MEGAMOUTH_SHARK_SPAWN_EGG = spawnEgg("megamouth_shark_spawn_egg", DwurdySharksModEntities.MEGAMOUTH_SHARK);
   public static final DeferredItem<Item> THRESHER_SHARK_SPAWN_EGG = spawnEgg("thresher_shark_spawn_egg", DwurdySharksModEntities.THRESHER_SHARK);
   public static final DeferredItem<Item> SEA_LION_SPAWN_EGG = spawnEgg("sea_lion_spawn_egg", DwurdySharksModEntities.SEA_LION);
   public static final DeferredItem<Item> SARDINE_SPAWN_EGG = spawnEgg("sardine_spawn_egg", DwurdySharksModEntities.SARDINE);
   public static final DeferredItem<Item> SHOAL_SPAWN_EGG = spawnEgg("shoal_spawn_egg", DwurdySharksModEntities.SHOAL);
   public static final DeferredItem<Item> SHARK_MINION_SPAWN_EGG = spawnEgg("shark_minion_spawn_egg", DwurdySharksModEntities.SHARK_MINION);
   public static final DeferredItem<Item> RAW_SARDINE = food("raw_sardine", 1, 0.1F);
   public static final DeferredItem<Item> COOKED_SARDINE = food("cooked_sardine", 3, 1.0F);
   public static final DeferredItem<Item> SARDINE_BUCKET = bucket("sardine_bucket", DwurdySharksModEntities.SARDINE);
   public static final DeferredItem<Item> LEOPARD_SHARK_BUCKET = bucket("leopard_shark_bucket", DwurdySharksModEntities.LEOPARD_SHARK);
   public static final DeferredItem<Item> LEOPARD_SHARK_BUCKET_TAMED = bucket("leopard_shark_bucket_tamed", DwurdySharksModEntities.LEOPARD_SHARK);
   public static final DeferredItem<Item> SAWSHARK_BUCKET = bucket("sawshark_bucket", DwurdySharksModEntities.SAWSHARK);

   private DwurdySharksModItems() {
   }

   private static <T extends Mob> DeferredItem<Item> spawnEgg(String name, Supplier<EntityType<T>> type) {
      return REGISTRY.registerItem(name, properties -> new SpawnEggItem(properties.spawnEgg(type.get())));
   }

   private static DeferredItem<Item> bucket(String name, Supplier<? extends EntityType<? extends Mob>> type) {
      return REGISTRY.registerItem(name, properties -> new SharkBucketItem(type, properties));
   }

   private static DeferredItem<Item> food(String name, int nutrition, float saturation) {
      return REGISTRY.registerSimpleItem(name, properties -> properties.food(value(nutrition, saturation)));
   }

   /** @param container what is left in the hand; such a meal does not stack */
   private static DeferredItem<Item> meal(String name, int nutrition, float saturation, UnaryOperator<Item.Properties> more, Consumable consumable,
      Item container, @Nullable Supplier<MobEffectInstance> effect) {
      return REGISTRY.registerItem(name, properties -> new MealItem(
         more.apply(properties).stacksTo(1).food(value(nutrition, saturation), consumable).usingConvertsTo(container), effect));
   }

   private static FoodProperties value(int nutrition, float saturation) {
      return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
   }

   private static DeferredItem<Item> jagged(String name, ArmorType type) {
      return REGISTRY.registerSimpleItem(name, properties -> armor(properties, type));
   }

   private static Item.Properties armor(Item.Properties properties, ArmorType type) {
      return properties.humanoidArmor(DwurdySharksModArmorMaterials.JAGGED, type);
   }

   private static DeferredItem<Item> block(DeferredBlock<Block> block, String model, String texture) {
      return REGISTRY.registerItem(block.getId().getPath(), properties -> new AnimatedBlockItem(block.get(), properties.useBlockDescriptionPrefix(), model, texture));
   }
}
