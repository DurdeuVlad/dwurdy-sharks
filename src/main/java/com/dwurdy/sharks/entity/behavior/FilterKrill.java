package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.entity.KrillEntity;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;

/** Filter feeders swim to krill, alive or dropped as an item, and swallow it. */
public final class FilterKrill {
   private static final int INTERVAL_TICKS = 10;
   private static final double SEARCH_SIDE = 8.0;
   private static final double REACH_SIDE = 3.0;
   private static final float HEALED_BY_KRILL = 1.0F;

   private FilterKrill() {
   }

   public static void tick(Mob animal) {
      Stomach.tick(animal);
      if (!animal.isAlive() || !Nearby.isTurnOf(animal, INTERVAL_TICKS)) {
         return;
      }
      swallow(animal, Nearby.closest(animal, KrillEntity.class, SEARCH_SIDE, Entity::isAlive));
      swallow(animal, Nearby.closest(animal, ItemEntity.class, SEARCH_SIDE, item -> item.getItem().is(DwurdySharksModItems.KRILL_ITEM.get())));
   }

   private static void swallow(Mob animal, @Nullable Entity krill) {
      if (krill == null || Stomach.isFull(animal)) {
         return;
      }
      animal.getNavigation().moveTo(krill.getX(), krill.getY(), krill.getZ(), 1.0);
      if (krill.getBoundingBox().intersects(Nearby.cube(animal, REACH_SIDE))) {
         krill.discard();
         animal.level().playSound(null, animal.blockPosition(), SoundEvents.PANDA_BITE, SoundSource.NEUTRAL, 1.0F, 1.0F);
         if (Stomach.has(animal)) {
            Stomach.eat(animal, 1.0);
         } else {
            animal.setHealth(animal.getHealth() + HEALED_BY_KRILL);
         }
      }
   }
}
