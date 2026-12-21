package net.mcreator.sharks.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class DwurdySharksEntityTypeTags {
   public static final TagKey<EntityType<?>> LARGE_SHARKS = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "large_sharks")
   );
   public static final TagKey<EntityType<?>> AMBIENT_FISH = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "ambient_fish")
   );

   /** Attackers whose bite applies Bleeding. */
   public static final TagKey<EntityType<?>> CAUSES_BLEEDING = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "causes_bleeding")
   );
   /** Wild mobs that turn on whoever is bleeding nearby. */
   public static final TagKey<EntityType<?>> SMELLS_BLOOD = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "smells_blood")
   );
   public static final TagKey<EntityType<?>> AXODILE_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "axodile_prey")
   );
   public static final TagKey<EntityType<?>> BARRACUDA_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "barracuda_prey")
   );
   public static final TagKey<EntityType<?>> BASKING_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "basking_shark_prey")
   );
   public static final TagKey<EntityType<?>> BLACKTIP_REEF_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "blacktip_reef_shark_prey")
   );
   public static final TagKey<EntityType<?>> BLUE_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "blue_shark_prey")
   );
   public static final TagKey<EntityType<?>> BONNETHEAD_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "bonnethead_shark_prey")
   );
   public static final TagKey<EntityType<?>> BULL_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "bull_shark_prey")
   );
   public static final TagKey<EntityType<?>> COOKIECUTTER_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "cookiecutter_shark_prey")
   );
   public static final TagKey<EntityType<?>> GREATER_AXODILE_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "greater_axodile_prey")
   );
   public static final TagKey<EntityType<?>> GREATWHITESHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "greatwhiteshark_prey")
   );
   public static final TagKey<EntityType<?>> GREENLAND_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "greenland_shark_prey")
   );
   public static final TagKey<EntityType<?>> LEMON_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "lemon_shark_prey")
   );
   public static final TagKey<EntityType<?>> MAKO_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "mako_shark_prey")
   );
   public static final TagKey<EntityType<?>> MEGALODON_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "megalodon_prey")
   );
   public static final TagKey<EntityType<?>> PILOT_FISH_TARGETS = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "pilot_fish_targets")
   );
   public static final TagKey<EntityType<?>> REMORA_TARGETS = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "remora_targets")
   );
   public static final TagKey<EntityType<?>> THALASSOGER_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "thalassoger_prey")
   );
   public static final TagKey<EntityType<?>> TIGER_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "tiger_shark_prey")
   );
   public static final TagKey<EntityType<?>> WHALE_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "whale_shark_prey")
   );
   public static final TagKey<EntityType<?>> WHITETIP_SHARK_PREY = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "whitetip_shark_prey")
   );

   public static final TagKey<EntityType<?>> BARRACUDA_FRENZY_CLOSE = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "barracuda_frenzy_close")
   );
   public static final TagKey<EntityType<?>> BARRACUDA_FRENZY_MID = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "barracuda_frenzy_mid")
   );
   public static final TagKey<EntityType<?>> BARRACUDA_FRENZY_FAR = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "barracuda_frenzy_far")
   );
   public static final TagKey<EntityType<?>> DROPPED_FOOD_EATERS = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "dropped_food_eaters")
   );
   public static final TagKey<EntityType<?>> SHARKS = TagKey.create(
      Registries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "sharks")
   );

   private DwurdySharksEntityTypeTags() {
   }
}
