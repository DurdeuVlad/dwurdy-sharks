package com.dwurdy.sharks.entity.behavior;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/**
 * Per-entity cooldowns stored as the game time they end at. Unlike a boolean flag cleared by queued
 * work, an end time survives a server restart, a chunk unload and a crash without getting stuck.
 */
public final class EntityCooldown {
   private EntityCooldown() {
   }

   public static boolean isActive(Entity entity, String key, int durationTicks) {
      long remaining = entity.getPersistentData().getLongOr(key, 0L) - entity.level().getGameTime();
      // A remainder above the duration means the world clock was set back: treat it as expired.
      return remaining > 0L && remaining <= durationTicks;
   }

   public static void start(Entity entity, String key, int durationTicks) {
      CompoundTag data = entity.getPersistentData();
      data.putLong(key, entity.level().getGameTime() + durationTicks);
   }

   /** Starts the cooldown and returns true, or returns false while it is still running. */
   public static boolean tryStart(Entity entity, String key, int durationTicks) {
      if (isActive(entity, key, durationTicks)) {
         return false;
      }
      start(entity, key, durationTicks);
      return true;
   }
}
