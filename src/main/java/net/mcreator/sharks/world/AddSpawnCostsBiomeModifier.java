package net.mcreator.sharks.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mcreator.sharks.init.DwurdySharksModBiomeModifiers;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.MobSpawnCost;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder;

/**
 * Forge 1.20.1 port of NeoForge's {@code neoforge:add_spawn_costs} biome modifier, used by
 * data/dwurdysharks/forge/biome_modifier/*_spawn_costs.json. Same JSON shape:
 * {@code biomes}, {@code entity_types}, {@code spawn_cost: {energy_budget, charge}}.
 * Spawn costs are the vanilla spawn-potential mechanism that keeps a species from packing one area.
 */
public record AddSpawnCostsBiomeModifier(HolderSet<Biome> biomes, HolderSet<EntityType<?>> entityTypes, MobSpawnCost spawnCost) implements BiomeModifier {
   public static final Codec<AddSpawnCostsBiomeModifier> CODEC = RecordCodecBuilder.create(builder -> builder.group(
         Biome.LIST_CODEC.fieldOf("biomes").forGetter(AddSpawnCostsBiomeModifier::biomes),
         RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("entity_types").forGetter(AddSpawnCostsBiomeModifier::entityTypes),
         MobSpawnCost.CODEC.fieldOf("spawn_cost").forGetter(AddSpawnCostsBiomeModifier::spawnCost)
      ).apply(builder, AddSpawnCostsBiomeModifier::new));

   @Override
   public void modify(Holder<Biome> biome, Phase phase, Builder builder) {
      if (phase == Phase.ADD && this.biomes.contains(biome)) {
         for (Holder<EntityType<?>> type : this.entityTypes) {
            builder.getMobSpawnSettings().addMobCharge(type.value(), this.spawnCost.charge(), this.spawnCost.energyBudget());
         }
      }
   }

   @Override
   public Codec<? extends BiomeModifier> codec() {
      return DwurdySharksModBiomeModifiers.ADD_SPAWN_COSTS.get();
   }
}
