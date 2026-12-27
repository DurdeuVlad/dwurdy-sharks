package com.dwurdy.sharks.init;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The potions and how they are brewed, all from an awkward potion. */
@EventBusSubscriber
public final class DwurdySharksModPotions {
   private static final int THREE_MINUTES = 3 * 60 * 20;
   public static final DeferredRegister<Potion> REGISTRY = DeferredRegister.create(Registries.POTION, "dwurdysharks");
   public static final DeferredHolder<Potion, Potion> POTION_OF_SEALING = potion("potion_of_sealing", DwurdySharksModMobEffects.SEALING);
   public static final DeferredHolder<Potion, Potion> FRENZY_POTION = potion("frenzy_potion", DwurdySharksModMobEffects.FRENZY);
   public static final DeferredHolder<Potion, Potion> JAWS_POTION = potion("jaws_potion", DwurdySharksModMobEffects.JAWS);

   private DwurdySharksModPotions() {
   }

   private static DeferredHolder<Potion, Potion> potion(String id, Holder<MobEffect> effect) {
      return REGISTRY.register(id, () -> new Potion(id, new MobEffectInstance(effect, THREE_MINUTES)));
   }

   @SubscribeEvent
   public static void registerRecipes(RegisterBrewingRecipesEvent event) {
      PotionBrewing.Builder brewing = event.getBuilder();
      brewing.addMix(Potions.AWKWARD, DwurdySharksModItems.SUCKER.get(), POTION_OF_SEALING);
      brewing.addMix(Potions.AWKWARD, DwurdySharksModItems.SHARK_FIN.get(), FRENZY_POTION);
      brewing.addMix(Potions.AWKWARD, DwurdySharksModItems.RAW_BARRACUDA.get(), FRENZY_POTION);
      brewing.addMix(Potions.AWKWARD, DwurdySharksModItems.SHARK_TOOTH.get(), JAWS_POTION);
   }
}
