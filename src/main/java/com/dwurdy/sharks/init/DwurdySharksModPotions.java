package com.dwurdy.sharks.init;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

/** The potions and how they are brewed, all from an awkward potion. */
@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public final class DwurdySharksModPotions {
   private static final int THREE_MINUTES = 3 * 60 * 20;
   public static final DeferredRegister<Potion> REGISTRY = DeferredRegister.create(Registries.POTION, "dwurdysharks");
   public static final RegistryObject<Potion> POTION_OF_SEALING = potion("potion_of_sealing", DwurdySharksModMobEffects.SEALING);
   public static final RegistryObject<Potion> FRENZY_POTION = potion("frenzy_potion", DwurdySharksModMobEffects.FRENZY);
   public static final RegistryObject<Potion> JAWS_POTION = potion("jaws_potion", DwurdySharksModMobEffects.JAWS);

   private DwurdySharksModPotions() {
   }

   private static RegistryObject<Potion> potion(String id, Supplier<MobEffect> effect) {
      return REGISTRY.register(id, () -> new Potion(new MobEffectInstance(effect.get(), THREE_MINUTES)));
   }

   /** The same for a bottle to drink, to throw and to leave a cloud. */
   private static void brew(Item ingredient, Potion result) {
      BrewingRecipeRegistry.addRecipe(new IBrewingRecipe() {
         @Override
         public boolean isInput(ItemStack bottle) {
            return (bottle.is(Items.POTION) || bottle.is(Items.SPLASH_POTION) || bottle.is(Items.LINGERING_POTION))
               && PotionUtils.getPotion(bottle) == Potions.AWKWARD;
         }

         @Override
         public boolean isIngredient(ItemStack stack) {
            return stack.is(ingredient);
         }

         @Override
         public ItemStack getOutput(ItemStack bottle, ItemStack stack) {
            return this.isInput(bottle) && this.isIngredient(stack) ? PotionUtils.setPotion(new ItemStack(bottle.getItem()), result) : ItemStack.EMPTY;
         }
      });
   }

   @SubscribeEvent
   public static void registerRecipes(FMLCommonSetupEvent event) {
      // Mods set up in parallel and the recipes are a plain list, hence enqueueWork.
      event.enqueueWork(() -> {
         brew(DwurdySharksModItems.SUCKER.get(), POTION_OF_SEALING.get());
         brew(DwurdySharksModItems.SHARK_FIN.get(), FRENZY_POTION.get());
         brew(DwurdySharksModItems.RAW_BARRACUDA.get(), FRENZY_POTION.get());
         brew(DwurdySharksModItems.SHARK_TOOTH.get(), JAWS_POTION.get());
      });
   }
}
