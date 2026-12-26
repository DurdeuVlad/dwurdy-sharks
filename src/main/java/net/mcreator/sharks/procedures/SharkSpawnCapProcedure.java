package net.mcreator.sharks.procedures;

import java.util.EnumSet;
import java.util.Set;
import net.mcreator.sharks.init.DwurdySharksModGameRules;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

@EventBusSubscriber
public final class SharkSpawnCapProcedure {
   /** The direct result of something a player or mob did. Cancelling these would eat an item or an animal. */
   private static final Set<EntitySpawnReason> GAMEPLAY_SPAWNS = EnumSet.of(
      EntitySpawnReason.BUCKET, EntitySpawnReason.BREEDING, EntitySpawnReason.MOB_SUMMONED, EntitySpawnReason.CONVERSION, EntitySpawnReason.TRIGGERED);

   private SharkSpawnCapProcedure() {
   }

   @SubscribeEvent
   public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
      Mob mob = event.getEntity();
      EntityType<?> type = mob.getType();
      EntitySpawnReason spawnType = event.getSpawnType();
      if (GAMEPLAY_SPAWNS.contains(spawnType)) {
         return;
      }
      boolean manual = spawnType == EntitySpawnReason.SPAWN_ITEM_USE || spawnType == EntitySpawnReason.COMMAND || spawnType == EntitySpawnReason.DISPENSER;
      if (!manual && DwurdySharksConfig.isModEntity(type) && (!DwurdySharksConfig.SPAWNING_ENABLED.get() || !DwurdySharksConfig.speciesEnabled(type)
         || DwurdySharksConfig.isDimensionBlocked(event.getLevel().getLevel().dimension().identifier()))) {
         event.setSpawnCancelled(true);
         return;
      }
      TagKey<EntityType<?>> groupTag;
      if (type.builtInRegistryHolder().is(DwurdySharksEntityTypeTags.LARGE_SHARKS)) {
         groupTag = DwurdySharksEntityTypeTags.LARGE_SHARKS;
      } else if (type.builtInRegistryHolder().is(DwurdySharksEntityTypeTags.AMBIENT_FISH)) {
         groupTag = DwurdySharksEntityTypeTags.AMBIENT_FISH;
      } else {
         return;
      }
      if (isExempt(mob)) {
         return;
      }
      net.minecraft.world.level.gamerules.GameRules rules = event.getLevel().getLevel().getGameRules();
      if (manual && !rules.get(DwurdySharksModGameRules.ENFORCE_CAP_FOR_MANUAL_SPAWNS.get())) {
         return;
      }
      int cap = rules.get((groupTag == DwurdySharksEntityTypeTags.LARGE_SHARKS
         ? DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP
         : DwurdySharksModGameRules.AMBIENT_FISH_LOCAL_CAP).get());
      int radius = rules.get(DwurdySharksModGameRules.SPAWN_CAP_RADIUS.get());
      if (cap > 0 && radius > 0) {
         AABB area = mob.getBoundingBox().inflate(radius);
         long wildCount = event.getLevel().getLevel().getEntitiesOfClass(Entity.class, area,
            e -> e != mob && e.is(groupTag) && !isExempt(e)).size();
         if (wildCount >= cap) {
            event.setSpawnCancelled(true);
            return;
         }
      }
      boolean large = groupTag == DwurdySharksEntityTypeTags.LARGE_SHARKS;
      int globalGamerule = rules.get((large
         ? DwurdySharksModGameRules.LARGE_SHARK_GLOBAL_CAP
         : DwurdySharksModGameRules.AMBIENT_FISH_GLOBAL_CAP).get());
      int globalCap = globalGamerule >= 0 ? globalGamerule : (int) (large
         ? DwurdySharksConfig.LARGE_SHARK_GLOBAL_CAP.get()
         : DwurdySharksConfig.AMBIENT_FISH_GLOBAL_CAP.get());
      if (globalCap <= 0) {
         return;
      }
      long globalCount = 0;
      for (Entity e : event.getLevel().getLevel().getEntities().getAll()) {
         if (e != mob && e.is(groupTag) && !isExempt(e)) {
            globalCount++;
         }
      }
      if (globalCount >= globalCap) {
         event.setSpawnCancelled(true);
      }
   }

   private static boolean isExempt(Entity entity) {
      if (entity instanceof TamableAnimal tamable && tamable.isTame()) {
         return true;
      }
      return entity.hasCustomName() || (entity instanceof Mob mob && mob.isPersistenceRequired());
   }
}
