package com.dwurdy.sharks.init;

import com.dwurdy.sharks.effect.BleedingEffect;
import com.dwurdy.sharks.effect.DetachedEffect;
import com.dwurdy.sharks.effect.DryoutEffect;
import com.dwurdy.sharks.effect.FertilizedEffect;
import com.dwurdy.sharks.effect.FrenzyEffect;
import com.dwurdy.sharks.effect.JawsEffect;
import com.dwurdy.sharks.effect.MegaMouthEffect;
import com.dwurdy.sharks.effect.ParasiteEffect;
import com.dwurdy.sharks.effect.PreyEffect;
import com.dwurdy.sharks.effect.SealingEffect;
import com.dwurdy.sharks.effect.VortexEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DwurdySharksModMobEffects {
   public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(Registries.MOB_EFFECT, "dwurdysharks");
   public static final DeferredHolder<MobEffect, MobEffect> BLEEDING = REGISTRY.register("bleeding", BleedingEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> JAWS = REGISTRY.register("jaws", JawsEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> DRYOUT_EFFECT = REGISTRY.register("dryout_effect", DryoutEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> SEALING = REGISTRY.register("sealing", SealingEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> PARASITE = REGISTRY.register("parasite", ParasiteEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> DETACHED = REGISTRY.register("detached", DetachedEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> PREY = REGISTRY.register("prey", PreyEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> FRENZY = REGISTRY.register("frenzy", FrenzyEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> FERTILIZED = REGISTRY.register("fertilized", FertilizedEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> VORTEX = REGISTRY.register("vortex", VortexEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> MEGA_MOUTH = REGISTRY.register("mega_mouth", MegaMouthEffect::new);

   private DwurdySharksModMobEffects() {
   }
}
