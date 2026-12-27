package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Animals swim to food lying in the water and eat it. */
public final class EatDroppedFood {
   private static final int INTERVAL_TICKS = 10;
   private static final double SEARCH_SIDE = 8.0;
   private static final double REACH_SIDE = 2.5;
   private static final float HEALED_BY_FOOD = 2.0F;

   private EatDroppedFood() {
   }

   /**
    * For the species in the {@code dropped_food_eaters} tag, unless the setting is off.
    *
    * @return whether the animal ate something
    */
   public static boolean tick(Mob animal) {
      Stomach.tick(animal);
      return Nearby.isTurnOf(animal, INTERVAL_TICKS)
         && DwurdySharksConfig.ITEM_EATING_ENABLED.get()
         && animal.getType().is(DwurdySharksEntityTypeTags.DROPPED_FOOD_EATERS)
         && seek(animal, food -> food.has(DataComponents.FOOD), HEALED_BY_FOOD);
   }

   /** For a species that eats dropped food whatever the setting says, but not everything, and without being healed by it. */
   public static void tickPicky(Mob animal, Predicate<ItemStack> diet) {
      Stomach.tick(animal);
      if (Nearby.isTurnOf(animal, INTERVAL_TICKS)) {
         seek(animal, food -> food.has(DataComponents.FOOD) && diet.test(food), 0.0F);
      }
   }

   /**
    * For a species that knows exactly what it eats, unless the setting is off.
    *
    * @return whether the animal ate something
    */
   public static boolean tickOwnDiet(Mob animal, Predicate<ItemStack> diet) {
      Stomach.tick(animal);
      return Nearby.isTurnOf(animal, INTERVAL_TICKS) && DwurdySharksConfig.ITEM_EATING_ENABLED.get() && seek(animal, diet, HEALED_BY_FOOD);
   }

   private static boolean seek(Mob animal, Predicate<ItemStack> diet, float healing) {
      // A dying shark must not heal itself with its own drops: it would live on although the game counts it as dead.
      if (!animal.isAlive() || Stomach.isFull(animal)) {
         return false;
      }
      ItemEntity food = Nearby.closest(animal, ItemEntity.class, SEARCH_SIDE, item -> diet.test(item.getItem()));
      if (food == null) {
         return false;
      }

      animal.getNavigation().moveTo(food.getX(), food.getY(), food.getZ(), 1.0);
      if (!food.getBoundingBox().intersects(Nearby.cube(animal, REACH_SIDE))) {
         return false;
      }
      applyGoldenApple(animal, food.getItem());
      double nutrition = Stomach.nutrition(food.getItem());
      eatOne(animal, food);
      if (Stomach.has(animal)) {
         Stomach.eat(animal, nutrition);
      } else if (healing > 0.0F) {
         animal.setHealth(animal.getHealth() + healing);
      }
      return true;
   }

   /** Eats one item of the stack, with crumbs and a sound. */
   public static void eatOne(Mob animal, ItemEntity food) {
      ItemStack stack = food.getItem();
      if (animal.level() instanceof ServerLevel level) {
         level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack.copyWithCount(1)), food.getX(), food.getY() + 0.2, food.getZ(), 10, 0.1, 0.1, 0.1, 0.05);
      }
      animal.swing(InteractionHand.MAIN_HAND, true);
      animal.level().playSound(null, animal.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 1.0F, 1.0F);
      // A changed copy, because the entity only tells the players about a new stack.
      ItemStack rest = stack.copyWithCount(stack.getCount() - 1);
      if (rest.isEmpty()) {
         food.discard();
      } else {
         food.setItem(rest);
      }
   }

   /** Golden apples do for a shark what they do for a player. */
   private static void applyGoldenApple(LivingEntity animal, ItemStack food) {
      if (food.is(Items.ENCHANTED_GOLDEN_APPLE)) {
         animal.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 3, true, true));
         animal.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1, true, true));
         animal.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 6000, 0, true, true));
         animal.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 6000, 0, true, true));
      } else if (food.is(Items.GOLDEN_APPLE)) {
         animal.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 0, true, true));
         animal.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, true, true));
      }
   }
}
