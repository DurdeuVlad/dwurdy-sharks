package net.mcreator.sharks.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class DwurdySharksModPotions {
   public static final DeferredRegister<Potion> REGISTRY = DeferredRegister.create(Registries.POTION, "dwurdysharks");
   public static final RegistryObject<Potion> POTION_OF_SEALING = REGISTRY.register(
      "potion_of_sealing", () -> new Potion(new MobEffectInstance[]{new MobEffectInstance(DwurdySharksModMobEffects.SEALING.get(), 3600, 0, false, true)})
   );
   public static final RegistryObject<Potion> FRENZY_POTION = REGISTRY.register(
      "frenzy_potion", () -> new Potion(new MobEffectInstance[]{new MobEffectInstance(DwurdySharksModMobEffects.FRENZY.get(), 3600, 0, false, true)})
   );
   public static final RegistryObject<Potion> JAWS_POTION = REGISTRY.register(
      "jaws_potion", () -> new Potion(new MobEffectInstance[]{new MobEffectInstance(DwurdySharksModMobEffects.JAWS.get(), 3600, 0, false, true)})
   );
}
