package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.dwurdy.sharks.init.DwurdySharksModGameRules;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber
public final class SpawnLimits {
   /** The direct result of something a player or mob did. Cancelling these would eat an item or an animal. */
   private static final Set<MobSpawnType> GAMEPLAY_SPAWNS = EnumSet.of(
      MobSpawnType.BUCKET, MobSpawnType.BREEDING, MobSpawnType.MOB_SUMMONED, MobSpawnType.CONVERSION, MobSpawnType.TRIGGERED);

   private SpawnLimits() {
   }

   @SubscribeEvent
   public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
      Mob mob = event.getEntity();
      EntityType<?> type = mob.getType();
      MobSpawnType spawnType = event.getSpawnType();
      if (GAMEPLAY_SPAWNS.contains(spawnType)) {
         return;
      }
      boolean manual = spawnType == MobSpawnType.SPAWN_EGG || spawnType == MobSpawnType.COMMAND || spawnType == MobSpawnType.DISPENSER;
      if (!manual && DwurdySharksConfig.isModEntity(type) && (!DwurdySharksConfig.SPAWNING_ENABLED.get() || !DwurdySharksConfig.speciesEnabled(type)
         || DwurdySharksConfig.isDimensionBlocked(event.getLevel().getLevel().dimension().location()))) {
         cancel(event);
         return;
      }
      if (spawnType == MobSpawnType.EVENT && type == DwurdySharksModEntities.THALASSOGER.get() && !DwurdySharksConfig.THALASSOGERS_IN_RAIDS.get()) {
         cancel(event);
         return;
      }
      if ((spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) && DwurdySharksConfig.isModEntity(type)
         && !DwurdySharksConfig.isSpawnDue(type, event.getLevel().getLevel(), mob.getRandom())) {
         event.setSpawnCancelled(true);
         return;
      }
      TagKey<EntityType<?>> groupTag;
      if (type.is(DwurdySharksEntityTypeTags.LARGE_SHARKS)) {
         groupTag = DwurdySharksEntityTypeTags.LARGE_SHARKS;
      } else if (type.is(DwurdySharksEntityTypeTags.AMBIENT_FISH)) {
         groupTag = DwurdySharksEntityTypeTags.AMBIENT_FISH;
      } else {
         return;
      }
      if (isExempt(mob)) {
         return;
      }
      net.minecraft.world.level.GameRules rules = event.getLevel().getLevel().getGameRules();
      if (manual && !rules.getBoolean(DwurdySharksModGameRules.ENFORCE_CAP_FOR_MANUAL_SPAWNS)) {
         return;
      }
      int cap = rules.getInt(groupTag == DwurdySharksEntityTypeTags.LARGE_SHARKS
         ? DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP
         : DwurdySharksModGameRules.AMBIENT_FISH_LOCAL_CAP);
      int radius = rules.getInt(DwurdySharksModGameRules.SPAWN_CAP_RADIUS);
      if (cap > 0 && radius > 0) {
         AABB area = mob.getBoundingBox().inflate(radius);
         long wildCount = event.getLevel().getLevel().getEntitiesOfClass(Entity.class, area,
            e -> e != mob && e.getType().is(groupTag) && !isExempt(e)).size();
         if (wildCount >= cap) {
            event.setSpawnCancelled(true);
            return;
         }
      }
      boolean large = groupTag == DwurdySharksEntityTypeTags.LARGE_SHARKS;
      int globalGamerule = rules.getInt(large
         ? DwurdySharksModGameRules.LARGE_SHARK_GLOBAL_CAP
         : DwurdySharksModGameRules.AMBIENT_FISH_GLOBAL_CAP);
      int globalCap = globalGamerule >= 0 ? globalGamerule : (int) (large
         ? DwurdySharksConfig.LARGE_SHARK_GLOBAL_CAP.get()
         : DwurdySharksConfig.AMBIENT_FISH_GLOBAL_CAP.get());
      if (globalCap <= 0) {
         return;
      }
      long globalCount = 0;
      for (Entity e : event.getLevel().getLevel().getEntities().getAll()) {
         if (e != mob && e.getType().is(groupTag) && !isExempt(e)) {
            globalCount++;
         }
      }
      if (globalCount >= globalCap) {
         event.setSpawnCancelled(true);
      }
   }

   private static void cancel(MobSpawnEvent.FinalizeSpawn event) {
      event.setSpawnCancelled(true);
      if (event.getSpawnType() == MobSpawnType.EVENT) {
         // A raid has already counted this one and would wait for it, so it has to leave properly.
         DwurdySharksMod.queueServerWork(1, event.getEntity()::discard);
      }
   }

   private static boolean isExempt(Entity entity) {
      if (entity instanceof TamableAnimal tamable && tamable.isTame()) {
         return true;
      }
      return entity.hasCustomName() || (entity instanceof Mob mob && mob.isPersistenceRequired());
   }
}
