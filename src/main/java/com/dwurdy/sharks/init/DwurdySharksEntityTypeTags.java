package com.dwurdy.sharks.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class DwurdySharksEntityTypeTags {
   public static final TagKey<EntityType<?>> LARGE_SHARKS = tag("large_sharks");
   public static final TagKey<EntityType<?>> AMBIENT_FISH = tag("ambient_fish");
   /** Attackers whose bite applies Bleeding. */
   public static final TagKey<EntityType<?>> CAUSES_BLEEDING = tag("causes_bleeding");
   /** Wild mobs that turn on whoever is bleeding nearby. */
   public static final TagKey<EntityType<?>> SMELLS_BLOOD = tag("smells_blood");
   public static final TagKey<EntityType<?>> AXODILE_PREY = tag("axodile_prey");
   public static final TagKey<EntityType<?>> BARRACUDA_PREY = tag("barracuda_prey");
   public static final TagKey<EntityType<?>> BASKING_SHARK_PREY = tag("basking_shark_prey");
   public static final TagKey<EntityType<?>> BLACKTIP_REEF_SHARK_PREY = tag("blacktip_reef_shark_prey");
   public static final TagKey<EntityType<?>> BLUE_SHARK_PREY = tag("blue_shark_prey");
   public static final TagKey<EntityType<?>> BONNETHEAD_SHARK_PREY = tag("bonnethead_shark_prey");
   public static final TagKey<EntityType<?>> BULL_SHARK_PREY = tag("bull_shark_prey");
   public static final TagKey<EntityType<?>> COOKIECUTTER_SHARK_PREY = tag("cookiecutter_shark_prey");
   public static final TagKey<EntityType<?>> GREATER_AXODILE_PREY = tag("greater_axodile_prey");
   public static final TagKey<EntityType<?>> GREATWHITESHARK_PREY = tag("greatwhiteshark_prey");
   public static final TagKey<EntityType<?>> GREENLAND_SHARK_PREY = tag("greenland_shark_prey");
   public static final TagKey<EntityType<?>> LEMON_SHARK_PREY = tag("lemon_shark_prey");
   public static final TagKey<EntityType<?>> MAKO_SHARK_PREY = tag("mako_shark_prey");
   public static final TagKey<EntityType<?>> MEGALODON_PREY = tag("megalodon_prey");
   public static final TagKey<EntityType<?>> PILOT_FISH_TARGETS = tag("pilot_fish_targets");
   public static final TagKey<EntityType<?>> REMORA_TARGETS = tag("remora_targets");
   public static final TagKey<EntityType<?>> THALASSOGER_PREY = tag("thalassoger_prey");
   public static final TagKey<EntityType<?>> TIGER_SHARK_PREY = tag("tiger_shark_prey");
   public static final TagKey<EntityType<?>> WHALE_SHARK_PREY = tag("whale_shark_prey");
   public static final TagKey<EntityType<?>> WHITETIP_SHARK_PREY = tag("whitetip_shark_prey");
   public static final TagKey<EntityType<?>> BARRACUDA_FRENZY_CLOSE = tag("barracuda_frenzy_close");
   public static final TagKey<EntityType<?>> BARRACUDA_FRENZY_MID = tag("barracuda_frenzy_mid");
   public static final TagKey<EntityType<?>> BARRACUDA_FRENZY_FAR = tag("barracuda_frenzy_far");
   public static final TagKey<EntityType<?>> DROPPED_FOOD_EATERS = tag("dropped_food_eaters");
   public static final TagKey<EntityType<?>> SHARKS = tag("sharks");   public static final TagKey<EntityType<?>> ANGELSHARK_PREY = tag("angelshark_prey");
   public static final TagKey<EntityType<?>> GOBLIN_SHARK_PREY = tag("goblin_shark_prey");
   public static final TagKey<EntityType<?>> LEOPARD_SHARK_PREY = tag("leopard_shark_prey");
   public static final TagKey<EntityType<?>> SAWSHARK_PREY = tag("sawshark_prey");
   public static final TagKey<EntityType<?>> MEGAMOUTH_SHARK_PREY = tag("megamouth_shark_prey");
   public static final TagKey<EntityType<?>> THRESHER_SHARK_PREY = tag("thresher_shark_prey");
   public static final TagKey<EntityType<?>> SEA_LION_PREY = tag("sea_lion_prey");
   public static final TagKey<EntityType<?>> SHARK_MINION_PREY = tag("shark_minion_prey");
   /** What dolphins hunt while the setting for it is on. */
   public static final TagKey<EntityType<?>> DOLPHIN_PREY = tag("dolphin_prey");
   /** What guardians and elder guardians hunt while the setting for it is on. */
   public static final TagKey<EntityType<?>> GUARDIAN_PREY = tag("guardian_prey");
   /** Animals a school of sardines does not swim away from. */
   public static final TagKey<EntityType<?>> SARDINES_IGNORE = tag("sardines_ignore");
   /** What a sea lion keeps away from. */
   public static final TagKey<EntityType<?>> SEA_LION_FEARS = tag("sea_lion_fears");
   /** A sea lion in the water flees to land from these. */
   public static final TagKey<EntityType<?>> HUNTS_SEA_LIONS = tag("hunts_sea_lions");
   /** Animals that flop as soon as they are on land. */
   public static final TagKey<EntityType<?>> FLOPS_LIKE_A_FISH = tag("flops_like_a_fish");
   /** Animals that only flop after a while on land. */
   public static final TagKey<EntityType<?>> FLOPS_WHEN_DRY = tag("flops_when_dry");
   /** Animals that can be full. */
   public static final TagKey<EntityType<?>> HAS_STOMACH = tag("has_stomach");
   /** Those among them that need a lot of food. */
   public static final TagKey<EntityType<?>> HAS_BIG_STOMACH = tag("has_big_stomach");

   private DwurdySharksEntityTypeTags() {
   }

   private static TagKey<EntityType<?>> tag(String name) {
      return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("dwurdysharks", name));
   }
}
