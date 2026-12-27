package com.dwurdy.sharks.init;

import com.dwurdy.sharks.effect.BleedingEffect;
import com.dwurdy.sharks.effect.DetachedEffect;
import com.dwurdy.sharks.effect.DryoutEffect;
import com.dwurdy.sharks.effect.FertilizedEffect;
import com.dwurdy.sharks.effect.FrenzyEffect;
import com.dwurdy.sharks.effect.JawsEffect;
import com.dwurdy.sharks.effect.ParasiteEffect;
import com.dwurdy.sharks.effect.PreyEffect;
import com.dwurdy.sharks.effect.SealingEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class DwurdySharksModMobEffects {
   public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(Registries.MOB_EFFECT, "dwurdysharks");
   public static final RegistryObject<MobEffect> BLEEDING = REGISTRY.register("bleeding", BleedingEffect::new);
   public static final RegistryObject<MobEffect> JAWS = REGISTRY.register("jaws", JawsEffect::new);
   public static final RegistryObject<MobEffect> DRYOUT_EFFECT = REGISTRY.register("dryout_effect", DryoutEffect::new);
   public static final RegistryObject<MobEffect> SEALING = REGISTRY.register("sealing", SealingEffect::new);
   public static final RegistryObject<MobEffect> PARASITE = REGISTRY.register("parasite", ParasiteEffect::new);
   public static final RegistryObject<MobEffect> DETACHED = REGISTRY.register("detached", DetachedEffect::new);
   public static final RegistryObject<MobEffect> PREY = REGISTRY.register("prey", PreyEffect::new);
   public static final RegistryObject<MobEffect> FRENZY = REGISTRY.register("frenzy", FrenzyEffect::new);
   public static final RegistryObject<MobEffect> FERTILIZED = REGISTRY.register("fertilized", FertilizedEffect::new);

   private DwurdySharksModMobEffects() {
   }
}
