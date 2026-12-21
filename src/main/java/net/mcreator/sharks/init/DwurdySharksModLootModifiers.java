package net.mcreator.sharks.init;

import com.mojang.serialization.Codec;
import net.mcreator.sharks.world.AddTableLootModifier;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class DwurdySharksModLootModifiers {
   public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> REGISTRY = DeferredRegister.create(
      ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "dwurdysharks"
   );
   public static final RegistryObject<Codec<AddTableLootModifier>> ADD_TABLE = REGISTRY.register(
      "add_table", () -> AddTableLootModifier.CODEC
   );
}
