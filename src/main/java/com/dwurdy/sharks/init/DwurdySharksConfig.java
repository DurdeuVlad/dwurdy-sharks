package com.dwurdy.sharks.init;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeConfigSpec;

public final class DwurdySharksConfig {
   private DwurdySharksConfig() {
   }

   public static final int CURRENT_CONFIG_VERSION = 1;
   public static final ForgeConfigSpec SPEC;
   public static final ForgeConfigSpec.IntValue CONFIG_VERSION;
   public static final ForgeConfigSpec.BooleanValue SPAWNING_ENABLED;
   public static final ForgeConfigSpec.BooleanValue OCEAN_ONLY;
   public static final ForgeConfigSpec.IntValue LARGE_SHARK_GLOBAL_CAP;
   public static final ForgeConfigSpec.IntValue AMBIENT_FISH_GLOBAL_CAP;
   public static final ForgeConfigSpec.DoubleValue SHARK_DAMAGE_MULTIPLIER;
   public static final ForgeConfigSpec.DoubleValue MEGALODON_DAMAGE;
   public static final ForgeConfigSpec.BooleanValue MEGALODON_ARMOR_BYPASS;
   public static final ForgeConfigSpec.DoubleValue SEEKER_SHARK_DAMAGE;
   public static final ForgeConfigSpec.DoubleValue SHARK_SPEED_MULTIPLIER;
   public static final ForgeConfigSpec.IntValue DRYOUT_DELAY_TICKS;
   public static final ForgeConfigSpec.IntValue DRYOUT_DURATION_TICKS;
   public static final ForgeConfigSpec.BooleanValue ITEM_EATING_ENABLED;
   public static final ForgeConfigSpec.BooleanValue SHARKS_ATTACK_BOATS;
   public static final ForgeConfigSpec.DoubleValue AGGRO_FOLLOW_RANGE_MULTIPLIER;
   public static final ForgeConfigSpec.IntValue HARD_DESPAWN_DISTANCE_BLOCKS;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCKED_DIMENSIONS;
   public static final ForgeConfigSpec.BooleanValue MOBS_BREAK_BLOCKS;
   public static final ForgeConfigSpec.BooleanValue LAND_MINE_ENABLED;
   public static final ForgeConfigSpec.BooleanValue LAND_MINE_BREAKS_BLOCKS;
   public static final ForgeConfigSpec.DoubleValue LAND_MINE_POWER;
   public static final ForgeConfigSpec.IntValue LAND_MINE_FUSE_TICKS;
   public static final ForgeConfigSpec.BooleanValue BLEEDING_ENABLED;
   public static final ForgeConfigSpec.BooleanValue PLAYERS_BLEED;
   public static final ForgeConfigSpec.DoubleValue BLEEDING_DAMAGE_PER_HIT;
   public static final ForgeConfigSpec.IntValue BLEEDING_INTERVAL_SECONDS;
   public static final ForgeConfigSpec.IntValue BLOOD_SCENT_RANGE_BLOCKS;
   public static final ForgeConfigSpec.IntValue BITE_WOUND_SECONDS;
   public static final ForgeConfigSpec.IntValue REFLECTED_WOUND_SECONDS;
   public static final ForgeConfigSpec.IntValue WEAPON_WOUND_SECONDS;
   public static final ForgeConfigSpec.IntValue JAWS_WOUND_SECONDS;
   public static final ForgeConfigSpec.BooleanValue PARASITE_ENABLED;
   public static final ForgeConfigSpec.IntValue PARASITE_ATTACHED_SECONDS;
   public static final ForgeConfigSpec.BooleanValue FEEDING_ENABLED;
   public static final ForgeConfigSpec.IntValue FEEDING_COOLDOWN_SECONDS;
   public static final ForgeConfigSpec.IntValue NURSE_SHARK_COOLDOWN_SECONDS;
   public static final ForgeConfigSpec.IntValue FEEDING_BONUS_DURATION_PERCENT;
   public static final ForgeConfigSpec.BooleanValue TAMING_ENABLED;
   public static final ForgeConfigSpec.IntValue TAMING_CHANCE_ONE_IN;
   public static final ForgeConfigSpec.IntValue HOMING_RANGE_BLOCKS;
   public static final ForgeConfigSpec.BooleanValue PLUSH_TRADE_ENABLED;
   public static final ForgeConfigSpec.IntValue PLUSH_TRADE_EMERALDS;
   public static final ForgeConfigSpec.BooleanValue MAKOS_BREACH;
   public static final ForgeConfigSpec.BooleanValue AXODILES_LEAP;
   public static final ForgeConfigSpec.BooleanValue GREATER_AXODILES_ROLL;
   public static final ForgeConfigSpec.BooleanValue SHARKS_FLOP_ON_LAND;
   public static final ForgeConfigSpec.BooleanValue SEA_LIONS_PLAY;
   public static final ForgeConfigSpec.BooleanValue STOMACH_ENABLED;
   public static final ForgeConfigSpec.IntValue STOMACH_SIZE;
   public static final ForgeConfigSpec.IntValue BIG_STOMACH_SIZE;
   public static final ForgeConfigSpec.IntValue STOMACH_DIGESTION_TICKS;
   public static final ForgeConfigSpec.IntValue STOMACH_HEALING_TICKS;
   public static final ForgeConfigSpec.DoubleValue STOMACH_BUCKET_FILLS;
   public static final ForgeConfigSpec.BooleanValue GUARDIANS_HUNT_SHARKS;
   public static final ForgeConfigSpec.BooleanValue DOLPHINS_HUNT_SARDINES;
   public static final ForgeConfigSpec.BooleanValue DOLPHINS_EAT_SARDINES;
   public static final ForgeConfigSpec.BooleanValue THALASSOGERS_IN_RAIDS;
   public static final ForgeConfigSpec.BooleanValue THRESHER_KEEP_CHARGES_ON_DEATH;
   public static final ForgeConfigSpec.BooleanValue MINION_HATCHING_ENABLED;
   public static final ForgeConfigSpec.BooleanValue SPETUM_LUNGE_ENABLED;
   public static final ForgeConfigSpec.BooleanValue BENS_SHARKS_STATS;
   public static final ForgeConfigSpec.IntValue THRESHER_CHARGES_PER_FEEDING;
   public static final ForgeConfigSpec.IntValue THRESHER_MAX_CHARGES;
   public static final ForgeConfigSpec.IntValue MINION_STORAGE_LIMIT;
   public static final ForgeConfigSpec.IntValue SPETUM_COOLDOWN_TICKS;
   public static final ForgeConfigSpec.DoubleValue THRESHER_DASH_SPEED;
   private static final Map<String, ForgeConfigSpec.BooleanValue> HUNTS_PLAYERS = new HashMap<>();
   private static final Map<String, ForgeConfigSpec.BooleanValue> SPECIES_FLAGS = new HashMap<>();
   private static final Map<String, ForgeConfigSpec.IntValue> SPECIES_SPAWN_CHANCES = new HashMap<>();
   private static final Map<String, ForgeConfigSpec.ConfigValue<String>> SPECIES_SPAWN_TIMES = new HashMap<>();
   private static final Map<String, ForgeConfigSpec.DoubleValue> SPECIES_DAMAGE_MULTIPLIERS = new HashMap<>();
   private static final Map<String, ForgeConfigSpec.DoubleValue> SPECIES_HEALTH_OVERRIDES = new HashMap<>();
   private static final Map<String, ForgeConfigSpec.DoubleValue> SPECIES_SPEED_MULTIPLIERS = new HashMap<>();

   static final String[] SPECIES_KEYS = {
      "angelshark", "axodile", "barracuda", "basking_shark", "blacktip_reef_shark", "blue_shark",
      "bonnethead_shark", "bull_shark", "cookiecutter_shark", "goblin_shark", "greater_axodile", "greatwhiteshark",
      "greenland_shark", "krill", "land_shark", "lemon_shark", "leopard_shark", "mako_shark",
      "megalodon", "megamouth_shark", "nurse_shark", "pilot_fish", "remora", "roll_particle",
      "sardine", "sawshark", "sea_lion", "shark_minion", "shoal", "thalassoger",
      "thresher_shark", "tiger_shark", "whale_shark", "whitetip_shark"
   };

   /** The deep ones that only come up in the dark. All others spawn by day and by night unless the config says otherwise. */
   private static final Set<String> NOCTURNAL = Set.of("goblin_shark", "megamouth_shark");
   /** Not List.of: a config file that lacks the setting makes NeoForge ask whether null is in the list. */
   public static final List<String> TIMES_OF_DAY = Arrays.asList("any", "day", "night");
   /** The species that hunt players once the aggression game rule is on. */
   static final String[] PLAYER_HUNTERS = {
      "barracuda", "blacktip_reef_shark", "blue_shark", "bonnethead_shark", "bull_shark", "cookiecutter_shark",
      "goblin_shark", "greatwhiteshark", "greenland_shark", "lemon_shark", "leopard_shark", "mako_shark",
      "megalodon", "nurse_shark", "sawshark", "thresher_shark", "tiger_shark", "whitetip_shark"
   };

   static {
      ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
      builder.comment(
         "Dwurdy Sharks server configuration. Gamerules remain the per-world runtime knobs (caps, aggression);",
         "this file holds global balance, defaults, and master toggles. Where a value exists in both places,",
         "a gamerule value of -1 means 'inherit this config'. Edits take effect as soon as the file is saved.",
         "The same settings can be changed in game or from the console with /dwurdysharks config."
      );
      CONFIG_VERSION = builder
         .comment("Schema version of this file. Managed by the mod; do not edit. If the file carries a newer",
            "version than the mod understands, a warning is logged at load.")
         .defineInRange("configVersion", 1, 1, Integer.MAX_VALUE);
      builder.push("spawning");
      SPAWNING_ENABLED = builder
         .comment("Master switch for natural dwurdysharks spawns. False cancels natural spawns of every mod species;",
            "manual spawns (/summon, spawn egg, dispenser, bucket, breeding) still work as an admin escape hatch.")
         .define("spawningEnabled", true);
      OCEAN_ONLY = builder
         .comment("True restricts water spawn predicates to biomes in the dwurdysharks:shark_spawning_oceans biome tag.",
            "Leopard sharks may also spawn in the shallows, the biomes in the tag dwurdysharks:shallows.",
            "False restores the pre-1.4.0 behavior of spawning in any water body (rivers, swamps, etc).")
         .define("oceanOnly", true);
      BLOCKED_DIMENSIONS = builder
         .comment("Dimensions where no dwurdysharks species spawns naturally, for example [\"minecraft:overworld\"].",
            "\"*\" means every dimension. Manual spawns still work. Default: empty.")
         .defineListAllowEmpty("blockedDimensions", List.of(), DwurdySharksConfig::isDimensionEntry);
      builder.comment("Per-species natural spawn toggles. False cancels natural spawns of that species only.").push("species");
      for (String species : SPECIES_KEYS) {
         SPECIES_FLAGS.put(species, builder.define(species + "Enabled", true));
      }
      builder.pop();
      builder.comment("How many of the natural spawns of a species really happen, in percent (default 100). 50 = half as many",
         "of them. To get more than normal, change the biome modifiers of the mod with a data pack.").push("chancePercent");
      for (String species : SPECIES_KEYS) {
         SPECIES_SPAWN_CHANCES.put(species, builder.defineInRange(species, 100, 0, 100));
      }
      builder.pop();
      builder.comment("When a species spawns naturally: \"any\", \"day\" or \"night\". Goblin and megamouth sharks come at night",
         "by default. Dimensions without day and night ignore this.").push("time");
      for (String species : SPECIES_KEYS) {
         SPECIES_SPAWN_TIMES.put(species, builder.defineInList(species, NOCTURNAL.contains(species) ? "night" : "any", TIMES_OF_DAY));
      }
      builder.pop().pop();
      builder.comment("Whole-dimension population ceilings. These are the GLOBAL caps; the per-radius local caps",
         "are gamerules (dwurdySharksLargeSharkLocalCap, dwurdySharksAmbientFishLocalCap,",
         "dwurdySharksSpawnCapRadius). A gamerule value of -1",
         "inherits the config value here. Effective cap 0 = unlimited.").push("population");
      LARGE_SHARK_GLOBAL_CAP = builder
         .comment("Maximum wild non-exempt LARGE_SHARKS-tagged entities per dimension (0 = unlimited).",
            "Counts entities across the entire dimension, not a radius. Exempt: tamed, named,",
            "persistence-required, bucket-released, and bred entities. Gamerule dwurdySharksLargeSharkGlobalCap",
            "overrides this per world when set >= 0.")
         .defineInRange("largeSharkGlobalCap", 0, 0, 100000);
      AMBIENT_FISH_GLOBAL_CAP = builder
         .comment("Same as largeSharkGlobalCap but for the AMBIENT_FISH tag (krill, remora, pilot fish,",
            "sardines and their shoals). Gamerule dwurdySharksAmbientFishGlobalCap overrides per world when set >= 0.")
         .defineInRange("ambientFishGlobalCap", 0, 0, 100000);
      builder.pop();
      builder.comment("Damage balance. Effective damage = base damage x sharkDamageMultiplier x speciesMultiplier;",
         "megalodonDamage replaces the Megalodon's attribute base before multipliers apply.").push("damage");
      BENS_SHARKS_STATS = builder
         .comment("True: the sharks both mods have get the health, armor, damage, speed and sight they have in Ben's Sharks 1.3.0.",
            "False (default): they keep the values this mod always had. The settings below apply on top of either.")
         .define("bensSharksStats", false);
      SHARK_DAMAGE_MULTIPLIER = builder
         .comment("Global multiplier applied to all shark attack damage (1.0 = unchanged). Range: 0-100.")
         .defineInRange("sharkDamageMultiplier", 1.0, 0.0, 100.0);
      MEGALODON_DAMAGE = builder
         .comment("Absolute base damage for Megalodon hits, before multipliers (default 20.0 = current balance).")
         .defineInRange("megalodonDamage", 20.0, 0.0, 1000.0);
      MEGALODON_ARMOR_BYPASS = builder
         .comment("False (default, recommended): Megalodon damage is reduced by armor like every other attack.",
            "True routes Megalodon hits through the dwurdysharks:megalodon_bite damage type, which bypasses armor.")
         .define("megalodonArmorBypass", false);
      SEEKER_SHARK_DAMAGE = builder
         .comment("Magic damage of the Thalassoger's homing seeker shark (default 10.0 = 5 hearts). It ignores armor",
            "but a raised shield blocks it.")
         .defineInRange("seekerSharkDamage", 10.0, 0.0, 1000.0);
      builder.comment("Per-species damage multipliers, stacked with sharkDamageMultiplier (1.0 = unchanged).").push("speciesMultiplier");
      for (String species : SPECIES_KEYS) {
         SPECIES_DAMAGE_MULTIPLIERS.put(species, builder.defineInRange(species, 1.0, 0.0, 100.0));
      }
      builder.pop();
      builder.comment("Per-species absolute max-health overrides in half-hearts (0 = inherit the entity's base value).").push("speciesHealth");
      for (String species : SPECIES_KEYS) {
         SPECIES_HEALTH_OVERRIDES.put(species, builder.defineInRange(species, 0.0, 0.0, 100000.0));
      }
      builder.pop().pop();
      builder.comment("Movement speed balance. Effective speed = species base speed x sharkSpeedMultiplier",
         "x speciesMultiplier.").push("movement");
      SHARK_SPEED_MULTIPLIER = builder
         .comment("Global multiplier applied to every mod entity's movement speed (1.0 = unchanged).",
            "Range: 0-100. Applies at once, also to entities that are already loaded.")
         .defineInRange("sharkSpeedMultiplier", 1.0, 0.0, 100.0);
      builder.comment("Per-species speed multipliers, stacked with sharkSpeedMultiplier (1.0 = unchanged).").push("speciesMultiplier");
      for (String species : SPECIES_KEYS) {
         SPECIES_SPEED_MULTIPLIERS.put(species, builder.defineInRange(species, 1.0, 0.0, 100.0));
      }
      builder.pop().pop();
      builder.comment("Behavior toggles and timings.").push("behavior");
      DRYOUT_DELAY_TICKS = builder
         .comment("Ticks out of water before the dryout effect starts (default 600 = 30 s). 0 disables dryout",
            "entirely. Counter persists per entity; lowering mid-session applies sooner, raising delays.")
         .defineInRange("dryoutDelayTicks", 600, 0, 72000);
      DRYOUT_DURATION_TICKS = builder
         .comment("Duration in ticks of each dryout effect application (default 600 = 30 s). Minimum 20.")
         .defineInRange("dryoutDurationTicks", 600, 20, 72000);
      ITEM_EATING_ENABLED = builder
         .comment("True (default): sharks may consume dropped food items. False disables item eating mod-wide.")
         .define("itemEatingEnabled", true);
      SHARKS_ATTACK_BOATS = builder
         .comment("True: large sharks (large_sharks tag) actively seek out and ram boats or chest boats",
            "carrying passengers, breaking the boat after a few hits, a border or moat deterrent.",
            "False (default): sharks ignore boats. Tamed sharks never attack boats; empty boats are",
            "ignored. Independent of the dwurdySharksAggressiveSharks gamerule.")
         .define("sharksAttackBoats", false);
      AGGRO_FOLLOW_RANGE_MULTIPLIER = builder
         .comment("Multiplier on FOLLOW_RANGE, i.e. how far aggressive sharks notice and chase targets",
            "(1.0 = unchanged). Range: 0.1-10.")
         .defineInRange("aggroFollowRangeMultiplier", 1.0, 0.1, 10.0);
      MOBS_BREAK_BLOCKS = builder
         .comment("True (default): axodiles break ice and bonnethead sharks trim tall seagrass, as long as the mobGriefing",
            "gamerule allows it. False stops only the mobs of this mod and leaves creepers and endermen alone.")
         .define("mobsBreakBlocks", true);
      MAKOS_BREACH = builder
         .comment("True (default): a mako just below the surface leaps out of the water at a target above it, such as a",
            "player in a boat, at most once every 15 seconds.")
         .define("makosBreach", true);
      AXODILES_LEAP = builder
         .comment("True (default): axodiles and greater axodiles leap at their target, out of the water and on land.")
         .define("axodilesLeap", true);
      GREATER_AXODILES_ROLL = builder
         .comment("True (default): on the ground a greater axodile rolls itself up and charges. It hits hard and wears out a",
            "raised shield, but is dazed for 3 seconds when it runs into something. False: it only walks and bites.")
         .define("greaterAxodilesRoll", true);
      SHARKS_FLOP_ON_LAND = builder
         .comment("True (default): out of the water small sharks and fish flop about at once (tag dwurdysharks:flops_like_a_fish),",
            "bigger ones after 15 seconds (tag dwurdysharks:flops_when_dry).")
         .define("sharksFlopOnLand", true);
      SEA_LIONS_PLAY = builder
         .comment("True (default): sea lions throw each other items that a player dropped. They never touch what someone lost",
            "by dying.")
         .define("seaLionsPlay", true);
      GUARDIANS_HUNT_SHARKS = builder
         .comment("True (default): guardians and elder guardians attack the animals in the tag dwurdysharks:guardian_prey.")
         .define("guardiansHuntSharks", true);
      DOLPHINS_HUNT_SARDINES = builder
         .comment("True (default): dolphins hunt the animals in the tag dwurdysharks:dolphin_prey.")
         .define("dolphinsHuntSardines", true);
      DOLPHINS_EAT_SARDINES = builder
         .comment("True (default): dolphins eat dropped items of the tag dwurdysharks:dolphin_snacks and are healed by them.")
         .define("dolphinsEatSardines", true);
      THALASSOGERS_IN_RAIDS = builder
         .comment("True (default): thalassogers come along in raids from the third wave on. False: raids go without them.")
         .define("thalassogersInRaids", true);
      builder.comment("Which species hunt players while the aggression gamerule is on. They always defend themselves.",
         "With the gamerule off, which is its default, these settings do nothing.").push("huntsPlayers");
      for (String species : PLAYER_HUNTERS) {
         HUNTS_PLAYERS.put(species, builder.define(species, true));
      }
      builder.pop().pop();
      builder.comment("Food fills the stomach of the animals in the tag dwurdysharks:has_stomach. A piece of food fills as much as it",
         "would give a player. The wounds of the animal heal from it, and time empties it.").push("stomach");
      STOMACH_ENABLED = builder
         .comment("True (default): a full animal eats nothing more, can't be fed, and leaves animals and zombies alone.",
            "False: animals are always hungry, and a meal heals them a little at once, as before 1.7.0.")
         .define("enabled", true);
      STOMACH_SIZE = builder
         .comment("How much fits in (default 20, like the hunger bar of a player).")
         .defineInRange("size", 20, 1, 1000);
      BIG_STOMACH_SIZE = builder
         .comment("How much fits into the animals of the tag dwurdysharks:has_big_stomach, the ones that live on krill (default 64).")
         .defineInRange("bigSize", 64, 1, 1000);
      STOMACH_BUCKET_FILLS = builder
         .comment("How much a bucket of fish or krill fills when a player feeds the animal (default 7.2, so the third one fills most sharks).")
         .defineInRange("bucketFills", 7.2, 0.0, 1000.0);
      STOMACH_DIGESTION_TICKS = builder
         .comment("Ticks until one unit is digested (default 1200 = 1 minute).")
         .defineInRange("digestionTicks", 1200, 20, 1728000);
      STOMACH_HEALING_TICKS = builder
         .comment("A wounded animal turns one unit into half a heart every so many ticks (default 40 = 2 seconds).")
         .defineInRange("healingTicks", 40, 1, 72000);
      builder.pop();
      builder.comment("The land mine.").push("landMine");
      LAND_MINE_ENABLED = builder
         .comment("False: land mines never go off, whatever touches them. They can still be crafted, placed and picked up.")
         .define("enabled", true);
      LAND_MINE_BREAKS_BLOCKS = builder
         .comment("True (default): the explosion breaks blocks. False: it only hurts players and mobs, so nobody can",
            "damage buildings with it.")
         .define("breaksBlocks", true);
      LAND_MINE_POWER = builder
         .comment("Strength of the explosion (default 3.5). TNT is 4, a creeper is 3.")
         .defineInRange("power", 3.5, 0.0, 20.0);
      LAND_MINE_FUSE_TICKS = builder
         .comment("Ticks between the click and the explosion (default 11, a bit over half a second; 20 ticks = 1 second).")
         .defineInRange("fuseTicks", 11, 1, 1200);
      builder.pop();
      builder.comment("The bleeding effect, from shark bites and from the weapons of this mod.").push("bleeding");
      BLEEDING_ENABLED = builder
         .comment("False: nothing bleeds, whatever the source.")
         .define("enabled", true);
      PLAYERS_BLEED = builder
         .comment("False: players never bleed, mobs still do.")
         .define("playersBleed", true);
      BLEEDING_DAMAGE_PER_HIT = builder
         .comment("Damage of each hit in half-hearts (default 1.0).")
         .defineInRange("damagePerHit", 1.0, 0.0, 1000.0);
      BLEEDING_INTERVAL_SECONDS = builder
         .comment("Seconds between two hits (default 3).")
         .defineInRange("damageIntervalSeconds", 3, 1, 60);
      BLOOD_SCENT_RANGE_BLOCKS = builder
         .comment("How far, in blocks, the mobs in the dwurdysharks:smells_blood tag notice someone who bleeds and turn on",
            "them (default 12). 0 = nobody is drawn by blood.")
         .defineInRange("scentRangeBlocks", 12, 0, 64);
      BITE_WOUND_SECONDS = builder
         .comment("How long a bite of the mobs in the dwurdysharks:causes_bleeding tag, or a hit with a Serrated weapon,",
            "makes the victim bleed (default 10 seconds). 0 = it doesn't.")
         .defineInRange("biteSeconds", 10, 0, 3600);
      REFLECTED_WOUND_SECONDS = builder
         .comment("How long someone bleeds after hitting an axodile, or a wearer of the full jagged armor, up close",
            "(default 5 seconds). 0 = they don't.")
         .defineInRange("reflectedSeconds", 5, 0, 3600);
      WEAPON_WOUND_SECONDS = builder
         .comment("How long a hit with the shark tooth club or the spetum makes the victim bleed (default 12 seconds).",
            "0 = it doesn't.")
         .defineInRange("weaponSeconds", 12, 0, 3600);
      JAWS_WOUND_SECONDS = builder
         .comment("How long a hit by someone with the Jaws effect makes the victim bleed (default 20 seconds). 0 = it doesn't.")
         .defineInRange("jawsSeconds", 20, 0, 3600);
      builder.pop();
      builder.comment("The cookiecutter shark that bites itself onto its victim.").push("parasite");
      PARASITE_ENABLED = builder
         .comment("False: cookiecutter sharks bite like any other shark and never attach themselves.")
         .define("enabled", true);
      PARASITE_ATTACHED_SECONDS = builder
         .comment("Seconds a cookiecutter shark stays attached before it lets go by itself (default 10).")
         .defineInRange("attachedSeconds", 10, 1, 3600);
      builder.pop();
      builder.comment("Feeding a wild or tamed shark a bucket of fish or krill for a reward. The items a shark gives are in the",
         "loot tables dwurdysharks:gameplay/feeding/<species>, which a datapack can replace.").push("feeding");
      FEEDING_ENABLED = builder
         .comment("False: sharks take no food from players and give no rewards.")
         .define("enabled", true);
      FEEDING_COOLDOWN_SECONDS = builder
         .comment("Seconds until the same shark can be fed again (default 300 = 5 minutes).")
         .defineInRange("cooldownSeconds", 300, 0, 86400);
      NURSE_SHARK_COOLDOWN_SECONDS = builder
         .comment("The same for the nurse shark, which heals the player (default 30).")
         .defineInRange("nurseSharkCooldownSeconds", 30, 0, 86400);
      FEEDING_BONUS_DURATION_PERCENT = builder
         .comment("Length of the effects a player gets for feeding, in percent of the normal length (default 100).",
            "0 = no effects.")
         .defineInRange("bonusDurationPercent", 100, 0, 1000);
      builder.pop();
      builder.comment("Taming nurse sharks, leopard sharks, land sharks and shark minions.").push("taming");
      TAMING_ENABLED = builder
         .comment("False: they can't be tamed, and refuse the food. Animals that are already tame stay tame.")
         .define("enabled", true);
      TAMING_CHANCE_ONE_IN = builder
         .comment("One feeding in this many tames the animal (default 3). 1 = the first feeding always works.")
         .defineInRange("chanceOneIn", 3, 1, 1000);
      builder.pop();
      builder.comment("Thresher sharks reward food with charges. Each one is a dash through the water, or through the rain: use",
         "any item that has no use of its own. The count stands beside the hotbar.").push("thresherCharges");
      THRESHER_CHARGES_PER_FEEDING = builder
         .comment("Charges for one feeding (default 3). 0 = no charges.")
         .defineInRange("chargesPerFeeding", 3, 0, 1000);
      THRESHER_MAX_CHARGES = builder
         .comment("The most charges a player can hold (default 99).")
         .defineInRange("maxCharges", 99, 1, 10000);
      THRESHER_DASH_SPEED = builder
         .comment("Strength of a dash (default 3.0, a trident with Riptide III).")
         .defineInRange("dashSpeed", 3.0, 0.1, 10.0);
      THRESHER_KEEP_CHARGES_ON_DEATH = builder
         .comment("True: a player keeps the charges after death. False (default): they are lost.")
         .define("keepOnDeath", false);
      builder.pop();

      builder.comment("The shark minion, which hatches from a thrown mutated egg.").push("sharkMinion");
      MINION_HATCHING_ENABLED = builder
         .comment("False: mutated eggs can't be thrown. They are still good for egg capsules.")
         .define("hatchFromEgg", true);
      MINION_STORAGE_LIMIT = builder
         .comment("How many fish a shark minion collects for its owner (default 64). 0 = it collects none.")
         .defineInRange("storageLimit", 64, 0, 64);
      builder.pop();

      builder.comment("The Maelstrom Bow, the Thalassoger and the spetum.").push("weapons");
      HOMING_RANGE_BLOCKS = builder
         .comment("How far, in blocks, the arrow of the Maelstrom Bow and the Thalassoger's seeker shark look for a target",
            "(default 15). 0 = they fly straight.")
         .defineInRange("homingRangeBlocks", 15, 0, 64);
      SPETUM_LUNGE_ENABLED = builder
         .comment("True (default): hold and release the use button with a spetum to lunge forward and strike everyone in front,",
            "or, with Riptide and in the water, to dash. False: it only stabs.")
         .define("spetumLunge", true);
      SPETUM_COOLDOWN_TICKS = builder
         .comment("Ticks between two lunges (default 30; 20 ticks = 1 second).")
         .defineInRange("spetumCooldownTicks", 30, 0, 1200);
      builder.pop();
      builder.comment("The shark plushie sold by expert shepherds. Changes apply to villagers that learn the trade from now on.")
         .push("sharkPlushTrade");
      PLUSH_TRADE_ENABLED = builder
         .comment("False: shepherds don't offer it.")
         .define("enabled", true);
      PLUSH_TRADE_EMERALDS = builder
         .comment("Price in emeralds (default 29).")
         .defineInRange("emeralds", 29, 1, 64);
      builder.pop();
      builder.comment("Despawn control for wild mod entities.").push("despawn");
      HARD_DESPAWN_DISTANCE_BLOCKS = builder
         .comment("Hard despawn distance in blocks for wild, non-exempt mod entities (default 128 = vanilla",
            "WATER_CREATURE behavior). Tamed, named, and persistence-required entities never despawn.",
            "Vanilla random soft-despawn (32-128 blocks) still applies; values below ~32 make soft-despawn",
            "unreachable. Range: 16-512.")
         .defineInRange("hardDespawnDistanceBlocks", 128, 16, 512);
      builder.pop();
      SPEC = builder.build();
   }

   private static boolean isDimensionEntry(Object entry) {
      return entry instanceof String text && (text.equals("*") || !text.isEmpty() && ResourceLocation.tryParse(text) != null);
   }

   public static boolean isDimensionBlocked(ResourceLocation dimension) {
      for (String entry : BLOCKED_DIMENSIONS.get()) {
         if (entry.equals("*") || dimension.equals(ResourceLocation.tryParse(entry))) {
            return true;
         }
      }
      return false;
   }

   public static boolean huntsPlayers(@Nullable EntityType<?> type) {
      ForgeConfigSpec.BooleanValue flag = HUNTS_PLAYERS.get(speciesKey(type));
      return flag == null || flag.get();
   }

   public static int ticks(ForgeConfigSpec.IntValue seconds) {
      return seconds.get() * 20;
   }

   public static boolean isModEntity(@Nullable EntityType<?> type) {
      if (type == null) {
         return false;
      }
      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
      return id != null && "dwurdysharks".equals(id.getNamespace());
   }

   @Nullable
   public static String speciesKey(@Nullable EntityType<?> type) {
      if (!isModEntity(type)) {
         return null;
      }
      return BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
   }

   public static boolean speciesEnabled(@Nullable EntityType<?> type) {
      if (!isModEntity(type)) {
         return true;
      }
      ForgeConfigSpec.BooleanValue flag = SPECIES_FLAGS.get(speciesKey(type));
      return flag == null || flag.get();
   }

   /** Whether the dice and the time of day let this natural spawn happen. */
   public static boolean isSpawnDue(EntityType<?> type, Level level, RandomSource random) {
      String species = speciesKey(type);
      ForgeConfigSpec.IntValue chance = SPECIES_SPAWN_CHANCES.get(species);
      if (chance == null) {
         return true;
      }
      String time = SPECIES_SPAWN_TIMES.get(species).get();
      if (!time.equals("any") && !level.dimensionType().hasFixedTime() && level.isDay() != time.equals("day")) {
         return false;
      }
      return chance.get() >= 100 || random.nextInt(100) < chance.get();
   }

   public static double damageMultiplier(@Nullable EntityType<?> type) {
      double global = SHARK_DAMAGE_MULTIPLIER.get();
      ForgeConfigSpec.DoubleValue perSpecies = SPECIES_DAMAGE_MULTIPLIERS.get(speciesKey(type));
      return perSpecies == null ? global : global * perSpecies.get();
   }

   public static double speedMultiplier(@Nullable EntityType<?> type) {
      double global = SHARK_SPEED_MULTIPLIER.get();
      ForgeConfigSpec.DoubleValue perSpecies = SPECIES_SPEED_MULTIPLIERS.get(speciesKey(type));
      return perSpecies == null ? global : global * perSpecies.get();
   }

   public static double healthOverride(@Nullable EntityType<?> type) {
      ForgeConfigSpec.DoubleValue override = SPECIES_HEALTH_OVERRIDES.get(speciesKey(type));
      return override == null ? 0.0 : override.get();
   }

   @Nullable
   public static ForgeConfigSpec.DoubleValue speciesDamageMultiplierValue(String speciesKey) {
      return SPECIES_DAMAGE_MULTIPLIERS.get(speciesKey);
   }

   @Nullable
   public static ForgeConfigSpec.DoubleValue speciesHealthOverrideValue(String speciesKey) {
      return SPECIES_HEALTH_OVERRIDES.get(speciesKey);
   }

   @Nullable
   public static ForgeConfigSpec.DoubleValue speciesSpeedMultiplierValue(String speciesKey) {
      return SPECIES_SPEED_MULTIPLIERS.get(speciesKey);
   }
}
