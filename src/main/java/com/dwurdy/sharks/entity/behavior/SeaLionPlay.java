package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.entity.SeaLionEntity;
import com.dwurdy.sharks.init.DwurdySharksItemTags;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Sea lions throw each other things that a player dropped. */
public final class SeaLionPlay {
   private static final int INTERVAL_TICKS = 5;
   private static final int COOLDOWN_TICKS = 15;
   private static final String COOLDOWN_KEY = "dwurdysharks_play_until";
   private static final String THROWN_BY_TAG = "dwurdysharks_thrown_by";
   private static final double SEARCH_SIDE = 16.0;
   private static final double REACH = 1.5;
   private static final double TOO_CLOSE_TO_PASS = 5.0;

   private SeaLionPlay() {
   }

   public static void tick(SeaLionEntity animal) {
      if (!Nearby.isTurnOf(animal, INTERVAL_TICKS) || !animal.isAlive() || animal.getTarget() != null) {
         return;
      }
      ItemEntity toy = Nearby.closest(animal, ItemEntity.class, SEARCH_SIDE, SeaLionPlay::isToy);
      if (toy == null) {
         return;
      }
      animal.getLookControl().setLookAt(toy);
      boolean ownThrow = toy.getPersistentData().getStringOr(THROWN_BY_TAG, "").equals(animal.getStringUUID());
      if (ownThrow && !toy.onGround() && !toy.isInWater()) {
         // It watches its throw.
         animal.getNavigation().stop();
      } else if (!animal.closerThan(toy, REACH)) {
         animal.getNavigation().moveTo(toy, 1.2);
      } else if (EntityCooldown.tryStart(animal, COOLDOWN_KEY, COOLDOWN_TICKS)) {
         toss(animal, toy);
      }
   }

   /** Only what a player threw. The belongings of someone who died, and what mobs leave behind, stay where they are. */
   private static boolean isToy(ItemEntity item) {
      return item.getOwner() instanceof Player && !item.getItem().is(DwurdySharksItemTags.SEA_LION_FOOD);
   }

   private static void toss(SeaLionEntity animal, ItemEntity toy) {
      RandomSource random = animal.getRandom();
      List<SeaLionEntity> friends = animal.level().getEntitiesOfClass(SeaLionEntity.class, Nearby.cube(animal, SEARCH_SIDE),
         other -> other != animal && other.isAlive() && !other.closerThan(animal, TOO_CLOSE_TO_PASS));
      Vec3 motion;
      if (friends.isEmpty()) {
         motion = new Vec3((random.nextDouble() - 0.5) * 0.4, 0.35 + random.nextDouble() * 0.15, (random.nextDouble() - 0.5) * 0.4);
      } else {
         Vec3 way = friends.get(random.nextInt(friends.size())).position().subtract(animal.position()).multiply(1.0, 0.0, 1.0);
         double distance = way.length();
         motion = distance < 0.01 ? new Vec3(0.0, 0.35, 0.0) : way.scale(Math.min(0.4, 0.15 + distance * 0.04) / distance).add(0.0, 0.35, 0.0);
      }
      toy.setDeltaMovement(toy.getDeltaMovement().add(motion));
      toy.needsSync = true;
      toy.getPersistentData().putString(THROWN_BY_TAG, animal.getStringUUID());
      animal.swing(InteractionHand.MAIN_HAND, true);
      animal.level().playSound(null, animal.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.2F, 2.0F);
   }
}
