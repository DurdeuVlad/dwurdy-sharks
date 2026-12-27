package com.dwurdy.sharks.init;

import com.dwurdy.sharks.enchantment.SeekingEnchantment;
import com.dwurdy.sharks.enchantment.SerratedEnchantment;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class DwurdySharksModEnchantments {
   public static final DeferredRegister<Enchantment> REGISTRY = DeferredRegister.create(Registries.ENCHANTMENT, "dwurdysharks");
   public static final RegistryObject<Enchantment> SERRATED = REGISTRY.register("serrated", SerratedEnchantment::new);
   public static final RegistryObject<Enchantment> SEEKING = REGISTRY.register("seeking", SeekingEnchantment::new);
}
