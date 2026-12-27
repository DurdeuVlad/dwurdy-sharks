package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.entity.BarracudaEntity;
import com.dwurdy.sharks.entity.KrillEntity;
import com.dwurdy.sharks.entity.OceanAnimal;
import com.dwurdy.sharks.entity.SardineEntity;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;

/**
 * What an animal of the tag {@code has_stomach} has eaten. Food fills it, wounds heal from it bit by bit, and time
 * empties it. A full animal eats nothing more and leaves prey alone, unless the prey hurt it.
 *
 * <p>Only the amount at a moment is stored. How much is left now follows from the clock, so nothing has to count down on
 * every tick, and an animal in a chunk nobody is near digests as well.
 */
public final class Stomach {
   /** Ben's Sharks used the same name, so sharks from its worlds are as full as they were. */
   private static final String CONTENT_TAG = "SharkStomach";
   private static final String SINCE_TAG = "dwurdysharks_stomach_since";

   private Stomach() {
   }

   public static boolean has(Mob animal) {
      return animal.is(DwurdySharksEntityTypeTags.HAS_STOMACH) && DwurdySharksConfig.STOMACH_ENABLED.get();
   }

   private static int size(Mob animal) {
      return (animal.is(DwurdySharksEntityTypeTags.HAS_BIG_STOMACH) ? DwurdySharksConfig.BIG_STOMACH_SIZE : DwurdySharksConfig.STOMACH_SIZE).get();
   }

   /** Whole units that were digested since the content was stored. */
   private static long digested(Mob animal) {
      CompoundTag data = animal.getPersistentData();
      long since = animal.level().getGameTime() - data.getLongOr(SINCE_TAG, 0L);
      // Without a start it comes from Ben's Sharks. Before its start the world clock was set back.
      return !data.contains(SINCE_TAG) || since < 0L ? 0L : since / DwurdySharksConfig.STOMACH_DIGESTION_TICKS.get();
   }

   public static double content(Mob animal) {
      return Math.max(0.0, animal.getPersistentData().getDoubleOr(CONTENT_TAG, 0.0) - digested(animal));
   }

   private static void change(Mob animal, double by) {
      CompoundTag data = animal.getPersistentData();
      long now = animal.level().getGameTime();
      double before = content(animal);
      long digested = digested(animal);
      // The unit that is being digested right now does not start over.
      long since = before == 0.0 || !data.contains(SINCE_TAG) || data.getLongOr(SINCE_TAG, 0L) > now
         ? now : data.getLongOr(SINCE_TAG, 0L) + digested * DwurdySharksConfig.STOMACH_DIGESTION_TICKS.get();
      data.putDouble(CONTENT_TAG, Math.max(0.0, Math.min(size(animal), before + by)));
      data.putLong(SINCE_TAG, since);
   }

   public static boolean isFull(Mob animal) {
      return has(animal) && content(animal) >= size(animal);
   }

   public static void eat(Mob animal, double nutrition) {
      change(animal, nutrition);
   }

   public static double nutrition(ItemStack food) {
      return food.has(DataComponents.FOOD) ? food.get(DataComponents.FOOD).nutrition() : 1;
   }

   /** Heals half a heart for one unit of food. Call it on every tick. */
   public static void tick(Mob animal) {
      if (Nearby.isTurnOf(animal, DwurdySharksConfig.STOMACH_HEALING_TICKS.get()) && animal.isAlive() && animal.getHealth() < animal.getMaxHealth()
         && has(animal) && content(animal) >= 1.0) {
         change(animal, -1.0);
         animal.heal(1.0F);
      }
   }

   /** Whether {@code hunter} is too full to go after {@code prey}. It still fights back, and still attacks players. */
   public static boolean spares(Mob hunter, LivingEntity prey) {
      return isPrey(hunter, prey) && prey != hunter.getLastHurtByMob() && isFull(hunter);
   }

   private static boolean isPrey(Mob hunter, LivingEntity other) {
      if (hunter instanceof BarracudaEntity) {
         // It never hunts sharks for food, it only defends itself against them.
         return !(other instanceof OceanAnimal) || other instanceof SardineEntity || other instanceof KrillEntity;
      }
      return other instanceof Animal || other instanceof WaterAnimal || other instanceof Zombie || other instanceof BarracudaEntity
         || other instanceof SardineEntity || other instanceof KrillEntity;
   }
}
