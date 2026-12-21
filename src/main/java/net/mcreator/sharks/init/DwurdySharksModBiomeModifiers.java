package net.mcreator.sharks.init;

import com.mojang.serialization.Codec;
import net.mcreator.sharks.world.AddSpawnCostsBiomeModifier;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class DwurdySharksModBiomeModifiers {
   public static final DeferredRegister<Codec<? extends BiomeModifier>> REGISTRY = DeferredRegister.create(
      ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, "dwurdysharks"
   );
   public static final RegistryObject<Codec<AddSpawnCostsBiomeModifier>> ADD_SPAWN_COSTS = REGISTRY.register(
      "add_spawn_costs", () -> AddSpawnCostsBiomeModifier.CODEC
   );
}
