package net.mcreator.sharks.init;

import net.mcreator.sharks.effect.BleedingEffect;
import net.mcreator.sharks.effect.DetachedEffect;
import net.mcreator.sharks.effect.DryoutEffect;
import net.mcreator.sharks.effect.FertilizedEffect;
import net.mcreator.sharks.effect.FrenzyEffect;
import net.mcreator.sharks.effect.JawsEffect;
import net.mcreator.sharks.effect.ParasiteEffect;
import net.mcreator.sharks.effect.PreyEffect;
import net.mcreator.sharks.effect.SealingEffect;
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

   private DwurdySharksModMobEffects() {
   }
}
