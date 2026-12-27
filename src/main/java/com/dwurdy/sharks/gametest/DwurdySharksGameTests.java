package com.dwurdy.sharks.gametest;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.entity.BullSharkEntity;
import com.dwurdy.sharks.entity.NurseSharkEntity;
import com.dwurdy.sharks.entity.WhaleSharkEntity;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Despawn;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.init.DwurdySharksBiomeTags;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.dwurdy.sharks.init.DwurdySharksModGameRules;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DwurdySharksMod.MODID)
@PrefixGameTestTemplate(true)
public class DwurdySharksGameTests {
   /**
    * Tests that place fake players, mutate gamerules/config across tick boundaries, or assert
    * shared-state-sensitive outcomes run under this lock: GameTest executes tests concurrently in
    * one dimension, so unlocked tests would see each other's players, caps, and config values.
    * Holders release at their terminal callback; the safety release prevents a timed-out test from
    * deadlocking the queue.
    */
   private static final java.util.concurrent.atomic.AtomicBoolean EXCLUSIVE = new java.util.concurrent.atomic.AtomicBoolean();

   /**
    * Runs {@code body} once no other exclusive test is running; retries every 20 ticks.
    * {@code body} receives the tick at which the lock was acquired — all timed scheduling inside
    * the body must be relative to it (runAtTickTime is absolute and timeouts count from placement).
    * {@code runTicks} is the body's expected runtime; a safety release fires just past it so a
    * crashed holder cannot deadlock the queue.
    */
   static void exclusive(GameTestHelper helper, long runTicks, java.util.function.LongConsumer body) {
      runExclusive(helper, runTicks, body);
   }

   private static void runExclusive(GameTestHelper helper, long runTicks, java.util.function.LongConsumer body) {
      if (EXCLUSIVE.compareAndSet(false, true)) {
         long base = helper.getTick();
         helper.runAtTickTime(base + runTicks + 40L, () -> EXCLUSIVE.set(false));
         try {
            body.accept(base);
         } catch (Throwable t) {
            EXCLUSIVE.set(false);
            throw t;
         }
      } else {
         helper.runAtTickTime(helper.getTick() + 20L, () -> runExclusive(helper, runTicks, body));
      }
   }

   static Runnable guarded(Runnable body) {
      return () -> {
         try {
            body.run();
         } catch (Throwable t) {
            EXCLUSIVE.set(false);
            throw t;
         }
      };
   }

   static Runnable guardedEnd(Runnable body) {
      return () -> {
         EXCLUSIVE.set(false);
         body.run();
      };
   }

   @GameTest(template = "pool", batch = "aggressive_off", timeoutTicks = 1500)
   public static void sharkIgnoresPlayerWhenRuleOff(GameTestHelper helper) {
      detachConfigWatcher();
      exclusive(helper, 250, base -> sharkIgnoresPlayerWhenRuleOffImpl(helper, base));
   }

   private static void sharkIgnoresPlayerWhenRuleOffImpl(GameTestHelper helper, long base) {
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      boolean prevAggro = level.getGameRules().getBoolean(DwurdySharksModGameRules.AGGRESSIVE_SHARKS);
      level.getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(false, level.getServer());
      fillPool(helper);
      BullSharkEntity shark = helper.spawn(DwurdySharksModEntities.BULL_SHARK.get(), 3, 2, 3);
      placeSurvivalPlayer(helper, 3, 2, 4);
      helper.runAtTickTime(base + 200L, guardedEnd(() -> {
         level.getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(prevAggro, level.getServer());
         helper.assertTrue(shark.getTarget() == null, "bull shark targeted a player with dwurdySharksAggressiveSharks=false");
         helper.succeed();
      }));
   }

   @GameTest(template = "pool", batch = "aggressive_on", timeoutTicks = 1500)
   public static void sharkTargetsPlayerWhenRuleOn(GameTestHelper helper) {
      detachConfigWatcher();
      exclusive(helper, 250, base -> sharkTargetsPlayerWhenRuleOnImpl(helper, base));
   }

   private static void sharkTargetsPlayerWhenRuleOnImpl(GameTestHelper helper, long base) {
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      boolean prevAggro = level.getGameRules().getBoolean(DwurdySharksModGameRules.AGGRESSIVE_SHARKS);
      level.getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(true, level.getServer());
      fillPool(helper);
      BullSharkEntity shark = helper.spawn(DwurdySharksModEntities.BULL_SHARK.get(), 3, 2, 3);
      ServerPlayer player = placeSurvivalPlayer(helper, 3, 2, 4);
      helper.succeedWhen(() -> {
         helper.assertTrue(shark.getTarget() == player, "bull shark did not target a player with dwurdySharksAggressiveSharks=true");
         level.getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(prevAggro, level.getServer());
         EXCLUSIVE.set(false);
      });
   }

   @GameTest(template = "pool", batch = "aggressive_whaleshark", timeoutTicks = 1500)
   public static void filterFeederIgnoresPlayerWhenRuleOn(GameTestHelper helper) {
      detachConfigWatcher();
      exclusive(helper, 250, base -> filterFeederIgnoresPlayerWhenRuleOnImpl(helper, base));
   }

   private static void filterFeederIgnoresPlayerWhenRuleOnImpl(GameTestHelper helper, long base) {
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      boolean prevAggro = level.getGameRules().getBoolean(DwurdySharksModGameRules.AGGRESSIVE_SHARKS);
      level.getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(true, level.getServer());
      fillPool(helper);
      WhaleSharkEntity shark = helper.spawn(DwurdySharksModEntities.WHALE_SHARK.get(), 3, 2, 3);
      placeSurvivalPlayer(helper, 3, 2, 4);
      helper.runAtTickTime(base + 200L, guardedEnd(() -> {
         level.getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(prevAggro, level.getServer());
         helper.assertTrue(shark.getTarget() == null, "whale shark targeted a player with dwurdySharksAggressiveSharks=true");
         helper.succeed();
      }));
   }

   @GameTest(template = "pool", batch = "aggressive_tamed", timeoutTicks = 1500)
   public static void tamedSharkDoesNotTargetOwner(GameTestHelper helper) {
      detachConfigWatcher();
      exclusive(helper, 250, base -> tamedSharkDoesNotTargetOwnerImpl(helper, base));
   }

   private static void tamedSharkDoesNotTargetOwnerImpl(GameTestHelper helper, long base) {
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      boolean prevAggro = level.getGameRules().getBoolean(DwurdySharksModGameRules.AGGRESSIVE_SHARKS);
      level.getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(true, level.getServer());
      fillPool(helper);
      NurseSharkEntity shark = helper.spawn(DwurdySharksModEntities.NURSE_SHARK.get(), 3, 2, 3);
      ServerPlayer owner = placeSurvivalPlayer(helper, 3, 2, 4);
      shark.tame(owner);
      helper.runAtTickTime(base + 200L, guardedEnd(() -> {
         level.getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(prevAggro, level.getServer());
         helper.assertTrue(shark.getTarget() == null, "tamed nurse shark targeted its owner with dwurdySharksAggressiveSharks=true");
         helper.succeed();
      }));
   }

   @GameTest(template = "pool", batch = "tamed_follow", timeoutTicks = 60)
   public static void tamedSharkDoesNotPathToOwnerOnLand(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      fillPool(helper);
      NurseSharkEntity shark = helper.spawn(DwurdySharksModEntities.NURSE_SHARK.get(), 2, 2, 2);
      ServerPlayer owner = placeSurvivalPlayer(helper, 2, 7, 2);
      shark.tame(owner);
      helper.runAtTickTime(3L, () -> {
         shark.getNavigation().stop();
         shark.followOwner();
         helper.assertTrue(shark.getNavigation().getPath() == null, "tamed shark pathed toward owner standing on land");

         BlockPos waterPos = helper.absolutePos(new BlockPos(3, 2, 4));
         owner.moveTo(waterPos.getX() + 0.5, waterPos.getY(), waterPos.getZ() + 0.5, 0.0F, 0.0F);
         helper.assertTrue(shark.getOwner() == owner, "getOwner did not resolve the mock player");
         helper.assertTrue(shark.isOwnedBy(owner), "isOwnedBy false for mock player");
         helper.assertTrue(
            level.getFluidState(BlockPos.containing(owner.position())).is(net.minecraft.tags.FluidTags.WATER), "owner position not in water"
         );
         helper.assertTrue(
            !level.getEntitiesOfClass(Player.class, net.minecraft.world.phys.AABB.ofSize(shark.position(), 64.0, 64.0, 64.0), e -> true).isEmpty(),
            "no player found in the 64-block AABB"
         );
         helper.assertTrue(shark.isInWaterOrBubble(), "shark itself is not in water after ticking");
         shark.getNavigation().stop();
         shark.followOwner();
         helper.assertTrue(shark.getNavigation().getPath() != null, "tamed shark did not path toward owner in water");
         helper.succeed();
      });
   }

   @GameTest(template = "pool", batch = "stress_population_100", timeoutTicks = 20000000, required = false)
   public static void sharkPopulation100TickCost(GameTestHelper helper) {
      detachConfigWatcher();
      runPopulationStress(helper, Integer.getInteger("sharks.stress.population", 100), "stress_population_100");
   }

   @GameTest(template = "pool", batch = "stress_population_500", timeoutTicks = 20000000, required = false)
   public static void sharkPopulation500TickCost(GameTestHelper helper) {
      detachConfigWatcher();
      runPopulationStress(helper, Integer.getInteger("sharks.stress.population.500", 500), "stress_population_500");
   }

   private static void runPopulationStress(GameTestHelper helper, int target, String tag) {
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      GameRules rules = level.getGameRules();
      rules.getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(true, level.getServer());
      int prevCramming = rules.getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
      rules.getRule(GameRules.RULE_MAX_ENTITY_CRAMMING).set(0, level.getServer());
      fillPool(helper);
      EntityType<?>[] types = new EntityType[]{
         DwurdySharksModEntities.BULL_SHARK.get(), DwurdySharksModEntities.TIGER_SHARK.get(),
         DwurdySharksModEntities.MAKO_SHARK.get(), DwurdySharksModEntities.LEMON_SHARK.get(),
         DwurdySharksModEntities.BLUE_SHARK.get(), DwurdySharksModEntities.BASKING_SHARK.get(),
         DwurdySharksModEntities.WHALE_SHARK.get(), DwurdySharksModEntities.BLACKTIP_REEF_SHARK.get(),
         DwurdySharksModEntities.BONNETHEAD_SHARK.get(), DwurdySharksModEntities.BARRACUDA.get()
      };
      BlockPos center = helper.absolutePos(new BlockPos(2, 1, 2));
      purgeModMobs(helper);
      int[] spawned = new int[]{0};
      long runSeconds = Long.getLong("sharks.stress.seconds", 300L);
      for (int i = 0; i < target; i++) {
         try {
            helper.spawn(types[i % types.length], 1 + i % 4, 1 + (i / 16) % 4, 1 + (i / 4) % 4);
            spawned[0]++;
         } catch (Throwable ignored) {
         }
      }
      placeSurvivalPlayer(helper, 3, 2, 4);
      long start = System.currentTimeMillis();
      scheduleEvery(helper, 1200, () -> {
         int alive = countModEntities(level, bounds(helper).inflate(4.0));
         for (int i = alive; i < target; i++) {
            try {
               helper.spawn(types[i % types.length], 1 + i % 4, 1 + (i / 16) % 4, 1 + (i / 4) % 4);
               spawned[0]++;
            } catch (Throwable ignored) {
            }
         }
         double mspt = tickAvgMs(level);
         double p95 = tickP95Ms(level);
         long elapsedSec = (System.currentTimeMillis() - start) / 1000;
         DwurdySharksMod.LOGGER.info(
            "[{}] {}s elapsed | {} spawned incl. top-up, {} alive of target {}, avg tick {} ms, p95 tick {} ms (dwurdySharksAggressiveSharks=true, survival player present)",
            tag, elapsedSec, spawned[0], alive, target, fmt(mspt), fmt(p95));
         helper.assertTrue(alive > 0, tag + " load vanished: no mod entities remain alive");
      });
      scheduleEvery(helper, 100, () -> {
         long elapsedSec = (System.currentTimeMillis() - start) / 1000;
         if (elapsedSec >= runSeconds) {
            int alive = countModEntities(level, bounds(helper).inflate(4.0));
            double p95 = tickP95Ms(level);
            helper.assertTrue(alive >= target / 4,
               tag + " sustained load decayed to " + alive + "/" + target + " despite top-up");
            double budget = tickBudget(target > 200 ? 75.0 : 50.0);
            helper.assertTrue(p95 < budget, tag + " P95 tick " + fmt(p95) + " ms exceeded " + fmt(budget) + " ms budget");
            rules.getRule(GameRules.RULE_MAX_ENTITY_CRAMMING).set(prevCramming, level.getServer());
            // The crowd pushes some of its own out of the pool, and those would swim into the next test.
            for (Mob mob : level.getEntitiesOfClass(Mob.class, bounds(helper).inflate(64.0), e -> DwurdySharksConfig.isModEntity(e.getType()))) {
               mob.discard();
            }
            helper.succeed();
         }
      });
   }

   @GameTest(template = "pool", batch = "stress_baseline", timeoutTicks = 20000000, required = false)
   public static void baselineIdleTickCost(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      BlockPos center = helper.absolutePos(new BlockPos(2, 1, 2));
      int leaked = purgeModMobs(helper);
      if (leaked > 0) {
         DwurdySharksMod.LOGGER.warn("[stress_baseline] purged {} mod entities leaked from earlier batches", leaked);
      }
      long start = System.currentTimeMillis();
      long runSeconds = Long.getLong("sharks.stress.seconds", 300L);
      scheduleEvery(helper, 100, () -> {
         long elapsedSec = (System.currentTimeMillis() - start) / 1000;
         if (elapsedSec >= runSeconds) {
            int remaining = countModEntities(level, bounds(helper));
            double mspt = tickAvgMs(level);
            double p95 = tickP95Ms(level);
            DwurdySharksMod.LOGGER.info(
               "[stress_baseline] no sharks ({} mod entities inside own bounds after purge), avg tick {} ms, p95 tick {} ms",
               remaining, fmt(mspt), fmt(p95));
            helper.assertTrue(remaining == 0, "baseline structure contaminated by " + remaining + " surviving mod entities");
            helper.assertTrue(p95 < 50.0, "baseline P95 tick " + fmt(p95) + " ms exceeded 50 ms");
            helper.succeed();
         }
      });
   }

   @GameTest(template = "pool", batch = "stress_dryout_beached", timeoutTicks = 20000000, required = false)
   public static void dryoutBeachedSharksTickCost(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      GameRules rules = level.getGameRules();
      int prevCramming = rules.getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
      rules.getRule(GameRules.RULE_MAX_ENTITY_CRAMMING).set(0, level.getServer());
      sealArena(helper);
      EntityType<?>[] types = new EntityType[]{
         DwurdySharksModEntities.BULL_SHARK.get(), DwurdySharksModEntities.TIGER_SHARK.get(),
         DwurdySharksModEntities.LEMON_SHARK.get(), DwurdySharksModEntities.BLUE_SHARK.get(),
         DwurdySharksModEntities.BLACKTIP_REEF_SHARK.get()
      };
      int[] spawned = new int[]{0};
      scheduleEvery(helper, 1200, () -> {
         for (int i = 0; i < 60; i++) {
            try {
               helper.spawn(types[i % types.length], 1 + i % 4, 1, 1 + i / 4 % 4);
               spawned[0]++;
            } catch (Throwable ignored) {
            }
         }
      });
      BlockPos center = helper.absolutePos(new BlockPos(2, 1, 2));
      long start = System.currentTimeMillis();
      long runSeconds = Long.getLong("sharks.stress.seconds", 300L);
      scheduleEvery(helper, 100, () -> {
         long elapsedSec = (System.currentTimeMillis() - start) / 1000;
         if (elapsedSec >= runSeconds) {
            for (int i = 0; i < 20; i++) {
               try {
                  helper.spawn(types[i % types.length], 1 + i % 4, 1, 1 + i / 4 % 4);
                  spawned[0]++;
               } catch (Throwable ignored) {
               }
            }
            int beached = countModEntities(level, bounds(helper).inflate(4.0));
            int queue = DwurdySharksMod.getPendingServerWork();
            double mspt = tickAvgMs(level);
            double p95 = tickP95Ms(level);
            DwurdySharksMod.LOGGER.info(
               "[stress_dryout] {} beached sharks spawned, {} alive (dryout path), workQueue={}, avg tick {} ms, p95 tick {} ms",
               spawned[0], beached, queue, fmt(mspt), fmt(p95));
            helper.assertTrue(beached > 0, "dryout stress load vanished: no beached sharks alive");
            rules.getRule(GameRules.RULE_MAX_ENTITY_CRAMMING).set(prevCramming, level.getServer());
            // The crowd pushes some of its own out of the pool, and those would swim into the next test.
            for (Mob mob : level.getEntitiesOfClass(Mob.class, bounds(helper).inflate(64.0), e -> DwurdySharksConfig.isModEntity(e.getType()))) {
               mob.discard();
            }
            helper.succeed();
         }
      });
   }

   @GameTest(template = "pool", batch = "stress_item_eat", timeoutTicks = 20000000, required = false)
   public static void droppedFoodEatersTickCost(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      level.getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(false, level.getServer());
      GameRules rules = level.getGameRules();
      int prevCramming = rules.getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
      rules.getRule(GameRules.RULE_MAX_ENTITY_CRAMMING).set(0, level.getServer());
      fillPool(helper);
      EntityType<?>[] types = new EntityType[]{
         DwurdySharksModEntities.BASKING_SHARK.get(), DwurdySharksModEntities.WHALE_SHARK.get(),
         DwurdySharksModEntities.TIGER_SHARK.get(), DwurdySharksModEntities.LEMON_SHARK.get(),
         DwurdySharksModEntities.BLUE_SHARK.get()
      };
      BlockPos center = helper.absolutePos(new BlockPos(2, 1, 2));
      purgeModMobs(helper);
      int[] spawned = new int[]{0};
      for (int i = 0; i < 70; i++) {
         try {
            helper.spawn(types[i % types.length], 1 + i % 4, 1 + i / 50, 1 + i / 4 % 4);
            spawned[0]++;
         } catch (Throwable ignored) {
         }
      }
      scheduleEvery(helper, 600, () -> {
         for (int i = 0; i < 30; i++) {
            BlockPos p = helper.absolutePos(new BlockPos(1 + i % 4, 2, 1 + i / 4 % 4));
            level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, p.getX(), p.getY(), p.getZ(),
               new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.APPLE)));
         }
         int eaters = countModEntities(level, bounds(helper).inflate(4.0));
         for (int i = eaters; i < 70; i++) {
            try {
               helper.spawn(types[i % types.length], 1 + i % 4, 1 + i / 50, 1 + i / 4 % 4);
               spawned[0]++;
            } catch (Throwable ignored) {
            }
         }
      });
      long start = System.currentTimeMillis();
      long runSeconds = Long.getLong("sharks.stress.seconds", 300L);
      scheduleEvery(helper, 100, () -> {
         long elapsedSec = (System.currentTimeMillis() - start) / 1000;
         if (elapsedSec >= runSeconds) {
            int alive = countModEntities(level, bounds(helper).inflate(4.0));
            double mspt = tickAvgMs(level);
            double p95 = tickP95Ms(level);
            DwurdySharksMod.LOGGER.info(
               "[stress_item_eat] {} eater sharks spawned incl. top-up ({} alive) + food drops every 600t, avg tick {} ms, p95 tick {} ms",
               spawned[0], alive, fmt(mspt), fmt(p95));
            helper.assertTrue(alive > 0, "item-eat stress load vanished: no mod entities remain alive");
            helper.assertTrue(p95 < tickBudget(50.0), "item-eat P95 tick " + fmt(p95) + " ms exceeded " + fmt(tickBudget(50.0)) + " ms budget");
            rules.getRule(GameRules.RULE_MAX_ENTITY_CRAMMING).set(prevCramming, level.getServer());
            // The crowd pushes some of its own out of the pool, and those would swim into the next test.
            for (Mob mob : level.getEntitiesOfClass(Mob.class, bounds(helper).inflate(64.0), e -> DwurdySharksConfig.isModEntity(e.getType()))) {
               mob.discard();
            }
            helper.succeed();
         }
      });
   }

   @GameTest(template = "pool", batch = "cap", timeoutTicks = 400)
   public static void localCapBoundsNaturalSpawns(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      GameRules rules = level.getGameRules();
      int prevCap = rules.getInt(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP);
      int prevRadius = rules.getInt(DwurdySharksModGameRules.SPAWN_CAP_RADIUS);
      boolean prevAggro = rules.getBoolean(DwurdySharksModGameRules.AGGRESSIVE_SHARKS);
      rules.getRule(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP).set(8, level.getServer());
      rules.getRule(DwurdySharksModGameRules.SPAWN_CAP_RADIUS).set(8, level.getServer());
      rules.getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(false, level.getServer());
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      purgeModMobs(helper);
      placeSurvivalPlayer(helper, 2, 2, 4);
      try {
         int admitted = 0;
         for (int i = 0; i < 40; i++) {
            Entity e = spawnAdmitted(DwurdySharksModEntities.BULL_SHARK.get(), level, base, MobSpawnType.NATURAL);
            if (e != null) {
               e.setInvulnerable(true);
               admitted++;
            }
         }
         helper.assertTrue(admitted == 8,
            "expected spawn plateau at dwurdySharksLargeSharkLocalCap=8, but " + admitted + " of 40 natural attempts were admitted");
         helper.runAtTickTime(40L, () -> {
            int inWorld = countLargeSharks(level, bounds(helper).inflate(4.0));
            helper.assertTrue(inWorld == 8,
               "in-world large shark count " + inWorld + " != cap 8 (cancelled spawns leaked into the world)");
            helper.succeed();
         });
      } finally {
         rules.getRule(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP).set(prevCap, level.getServer());
         rules.getRule(DwurdySharksModGameRules.SPAWN_CAP_RADIUS).set(prevRadius, level.getServer());
         rules.getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(prevAggro, level.getServer());
      }
   }

   @GameTest(template = "pool", batch = "cap_exemptions", timeoutTicks = 200)
   public static void capExemptSharksDoNotConsumeWildCap(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      GameRules rules = level.getGameRules();
      int prevCap = rules.getInt(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP);
      int prevRadius = rules.getInt(DwurdySharksModGameRules.SPAWN_CAP_RADIUS);
      boolean prevAggro = rules.getBoolean(DwurdySharksModGameRules.AGGRESSIVE_SHARKS);
      rules.getRule(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP).set(8, level.getServer());
      rules.getRule(DwurdySharksModGameRules.SPAWN_CAP_RADIUS).set(8, level.getServer());
      rules.getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(false, level.getServer());
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      purgeModMobs(helper);
      ServerPlayer owner = placeSurvivalPlayer(helper, 3, 2, 4);
      try {
         int admitted = 0;
         for (int i = 0; i < 12; i++) {
            Entity e = spawnAdmitted(DwurdySharksModEntities.BULL_SHARK.get(), level, base, MobSpawnType.NATURAL);
            if (e != null) {
               e.setInvulnerable(true);
               admitted++;
            }
         }
         helper.assertTrue(admitted == 8, "cap did not plateau at 8 during fill phase (admitted " + admitted + ")");

         NurseSharkEntity tamed = DwurdySharksModEntities.NURSE_SHARK.get().create(level);
         tamed.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
         tamed.tame(owner);
         BullSharkEntity named = DwurdySharksModEntities.BULL_SHARK.get().create(level);
         named.moveTo(base.getX() + 1.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
         named.setCustomName(Component.literal("Tagged"));
         BullSharkEntity persistent = DwurdySharksModEntities.BULL_SHARK.get().create(level);
         persistent.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 1.5, 0.0F, 0.0F);
         persistent.setPersistenceRequired();
         BullSharkEntity control = DwurdySharksModEntities.BULL_SHARK.get().create(level);
         control.moveTo(base.getX() + 1.5, base.getY(), base.getZ() + 1.5, 0.0F, 0.0F);

         for (Mob candidate : new Mob[]{tamed, named, persistent, control}) {
            ForgeEventFactory.onFinalizeSpawn(candidate, level, level.getCurrentDifficultyAt(base), MobSpawnType.NATURAL, null, null);
         }
         helper.assertTrue(level.addFreshEntity(tamed), "tamed shark spawn was cancelled despite tamed exemption");
         helper.assertTrue(level.addFreshEntity(named), "named shark spawn was cancelled despite custom-name exemption");
         helper.assertTrue(level.addFreshEntity(persistent), "persistent shark spawn was cancelled despite persistence exemption");
         helper.assertFalse(level.addFreshEntity(control), "9th wild shark joined the world despite a full cap");
         control.discard();

         helper.runAtTickTime(20L, () -> {
            int inWorld = countLargeSharks(level, bounds(helper).inflate(4.0));
            helper.assertTrue(inWorld == 11,
               "expected 8 wild + 3 exempt = 11 large sharks, found " + inWorld);
            helper.succeed();
         });
      } finally {
         rules.getRule(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP).set(prevCap, level.getServer());
         rules.getRule(DwurdySharksModGameRules.SPAWN_CAP_RADIUS).set(prevRadius, level.getServer());
         rules.getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(prevAggro, level.getServer());
      }
   }

   @GameTest(template = "pool", batch = "cap_abuse", timeoutTicks = 400)
   public static void capPlateausUnderAbuseSpawnStorm(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      GameRules rules = level.getGameRules();
      int prevCap = rules.getInt(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP);
      int prevRadius = rules.getInt(DwurdySharksModGameRules.SPAWN_CAP_RADIUS);
      boolean prevAggro = rules.getBoolean(DwurdySharksModGameRules.AGGRESSIVE_SHARKS);
      rules.getRule(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP).set(8, level.getServer());
      rules.getRule(DwurdySharksModGameRules.SPAWN_CAP_RADIUS).set(8, level.getServer());
      rules.getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(false, level.getServer());
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      purgeModMobs(helper);
      placeSurvivalPlayer(helper, 2, 2, 4);
      int attempts = Integer.getInteger("sharks.stress.abuseAttempts", 2000);
      try {
         int admitted = 0;
         for (int i = 0; i < attempts; i++) {
            Entity e = spawnAdmitted(DwurdySharksModEntities.BULL_SHARK.get(), level, base, MobSpawnType.NATURAL);
            if (e != null) {
               e.setInvulnerable(true);
               admitted++;
            }
         }
         int total = admitted;
         helper.assertTrue(total == 8,
            "abuse storm: " + attempts + " spawn attempts admitted " + total + ", expected cap plateau at 8");
         helper.runAtTickTime(60L, () -> {
            int inWorld = countLargeSharks(level, bounds(helper).inflate(4.0));
            helper.assertTrue(inWorld == 8, "post-storm in-world large sharks " + inWorld + " != 8");
         });
         helper.runAtTickTime(160L, () -> {
            double p95 = tickP95Ms(level);
            DwurdySharksMod.LOGGER.info("[stress_cap_abuse] {} attempts, {} admitted, post-settle p95 tick {} ms",
               attempts, total, fmt(p95));
            helper.assertTrue(p95 < tickBudget(50.0), "post-storm P95 tick " + fmt(p95) + " ms exceeded " + fmt(tickBudget(50.0)) + " ms budget");
            helper.succeed();
         });
      } finally {
         rules.getRule(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP).set(prevCap, level.getServer());
         rules.getRule(DwurdySharksModGameRules.SPAWN_CAP_RADIUS).set(prevRadius, level.getServer());
         rules.getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(prevAggro, level.getServer());
      }
   }

   @GameTest(template = "pool", batch = "cap_disabled", timeoutTicks = 1200)
   public static void capDisabledLoadIsReclaimed(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      GameRules rules = level.getGameRules();
      int prevCap = rules.getInt(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP);
      int prevRadius = rules.getInt(DwurdySharksModGameRules.SPAWN_CAP_RADIUS);
      boolean prevAggro = rules.getBoolean(DwurdySharksModGameRules.AGGRESSIVE_SHARKS);
      rules.getRule(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP).set(0, level.getServer());
      rules.getRule(DwurdySharksModGameRules.SPAWN_CAP_RADIUS).set(8, level.getServer());
      rules.getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(false, level.getServer());
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      purgeModMobs(helper);
      placeSurvivalPlayer(helper, 2, 2, 4);
      int target = Integer.getInteger("sharks.stress.capDisabledCount", 150);
      try {
         Runtime runtime = Runtime.getRuntime();
         System.gc();
         System.gc();
         long heapBefore = runtime.totalMemory() - runtime.freeMemory();
         int admitted = 0;
         java.util.List<Entity> spawned = new java.util.ArrayList<>();
         java.util.List<java.lang.ref.WeakReference<Entity>> tracked = new java.util.ArrayList<>();
         for (int i = 0; i < target; i++) {
            BlockPos pos = helper.absolutePos(new BlockPos(1 + i % 4, 1 + i / 60, 1 + i / 4 % 4));
            Entity e = spawnAdmitted(DwurdySharksModEntities.BULL_SHARK.get(), level, pos, MobSpawnType.NATURAL);
            if (e != null) {
               e.setInvulnerable(true);
               spawned.add(e);
               tracked.add(new java.lang.ref.WeakReference<>(e));
               admitted++;
            }
         }
         helper.assertTrue(admitted == target,
            "cap disabled (cap=0) still rejected " + (target - admitted) + " of " + target + " natural spawns");
         int total = admitted;
         helper.runAtTickTime(300L, () -> {
            // Count by identity, not by box: 150 crammed bull sharks on 1.20.1 get shoved through
            // the arena walls by entity push, which is movement, not reclamation. The contract
            // here is that nothing removes them before the despawn phase.
            int alive = 0;
            java.util.Map<String, Integer> removed = new java.util.TreeMap<>();
            for (Entity e : spawned) {
               if (e.isRemoved()) {
                  removed.merge(String.valueOf(e.getRemovalReason()), 1, Integer::sum);
               } else {
                  alive++;
               }
            }
            double p95 = tickP95Ms(level);
            DwurdySharksMod.LOGGER.info("[stress_cap_disabled] {} spawned, {} alive, loaded p95 tick {} ms",
               total, alive, fmt(p95));
            helper.assertTrue(alive == total,
               "cap-disabled population shrank before despawn phase: " + alive + "/" + total + " removed " + removed);
            for (Entity e : spawned) {
               e.discard();
            }
            // Drop the references so the heap check below measures the mod, not this list.
            spawned.clear();
            for (Mob mob : level.getEntitiesOfClass(Mob.class, bounds(helper).inflate(4.0),
               e -> DwurdySharksConfig.isModEntity(e.getType()))) {
               mob.discard();
            }
         });
         // The *IsHurt procedures queue a 600-tick "reset animation" task per hit (MCreator
         // queueServerWork), and crammed sharks take cramming damage, so each task holds its shark
         // until it runs. Reclaim is only checked once every task queued by tick 300 has drained.
         helper.runAtTickTime(940L, () -> {
            System.gc();
            System.gc();
         });
         helper.runAtTickTime(1000L, () -> {
            long heapAfter = runtime.totalMemory() - runtime.freeMemory();
            long deltaMb = (heapAfter - heapBefore) / (1024 * 1024);
            int remaining = countModEntities(level, bounds(helper).inflate(4.0));
            DwurdySharksMod.LOGGER.info(
               "[stress_cap_disabled] heap before {} MB, after despawn+GC {} MB, delta {} MB, {} mod entities remaining",
               heapBefore / (1024 * 1024), heapAfter / (1024 * 1024), deltaMb, remaining);
            helper.assertTrue(remaining == 0, remaining + " cap-disabled entities survived despawn");
            // Leak check by identity: every discarded shark must be collectable. The raw heap delta
            // is only logged, because 32 other GameTests allocate concurrently on the same heap
            // and moved it by 125-145 MB between otherwise identical runs.
            long leaked = tracked.stream().filter(ref -> ref.get() != null).count();
            DwurdySharksMod.LOGGER.info("[stress_cap_disabled] {} of {} discarded sharks still strongly reachable after GC",
               leaked, tracked.size());
            if (leaked > 0 && System.getProperty("sharks.heapDumpOnLeak") != null) {
               try {
                  java.lang.management.ManagementFactory.newPlatformMXBeanProxy(java.lang.management.ManagementFactory.getPlatformMBeanServer(),
                     "com.sun.management:type=HotSpotDiagnostic", com.sun.management.HotSpotDiagnosticMXBean.class)
                     .dumpHeap(System.getProperty("sharks.heapDumpOnLeak"), true);
               } catch (Exception ex) {
                  DwurdySharksMod.LOGGER.error("heap dump failed", ex);
               }
            }
            helper.assertTrue(leaked == 0, leaked + " of " + tracked.size()
               + " discarded cap-disabled sharks are still reachable after GC (entity reference leak); heap delta " + deltaMb + " MB");
            helper.succeed();
         });
      } finally {
         rules.getRule(DwurdySharksModGameRules.LARGE_SHARK_LOCAL_CAP).set(prevCap, level.getServer());
         rules.getRule(DwurdySharksModGameRules.SPAWN_CAP_RADIUS).set(prevRadius, level.getServer());
         rules.getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(prevAggro, level.getServer());
      }
   }

   @GameTest(template = "pool", batch = "spawn_biomes", timeoutTicks = 300)
   public static void naturalSpawnsRejectedOutsideOceanBiomes(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      helper.assertTrue(DwurdySharksConfig.OCEAN_ONLY.get(),
         "oceanOnly config is disabled; the ocean-biome spawn gate cannot be verified");
      fillPool(helper);
      BlockPos waterPos = helper.absolutePos(new BlockPos(2, 1, 2));
      helper.assertTrue(level.getBlockState(waterPos).is(Blocks.WATER), "test setup broken: spawn position is not water");
      helper.assertTrue(level.getBlockState(waterPos.above()).is(Blocks.WATER), "test setup broken: no water above spawn position");

      for (ResourceKey<Biome> key : new ResourceKey[]{Biomes.RIVER, Biomes.FROZEN_RIVER, Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.PLAINS}) {
         fillTestBiome(helper, key);
         helper.assertTrue(level.getBiome(waterPos).is(key), "biome " + key.location() + " not readable at spawn position after fill");
         helper.assertFalse(
            SpawnPlacements.checkSpawnRules(DwurdySharksModEntities.BULL_SHARK.get(), level, MobSpawnType.NATURAL, waterPos, level.random),
            "spawn predicate accepted bull shark in non-ocean biome " + key.location());
      }
      for (ResourceKey<Biome> key : new ResourceKey[]{Biomes.WARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.OCEAN}) {
         fillTestBiome(helper, key);
         helper.assertTrue(level.getBiome(waterPos).is(key), "biome " + key.location() + " not readable at spawn position after fill");
         helper.assertTrue(
            SpawnPlacements.checkSpawnRules(DwurdySharksModEntities.BULL_SHARK.get(), level, MobSpawnType.NATURAL, waterPos, level.random),
            "spawn predicate rejected bull shark in ocean biome " + key.location());
      }

      List<String> offenders = new ArrayList<>();
      int oceanSpawnBiomes = 0;
      for (Holder.Reference<Biome> biome : level.registryAccess().registryOrThrow(Registries.BIOME).holders().toList()) {
         Set<ResourceLocation> modTypes = new HashSet<>();
         for (MobCategory category : MobCategory.values()) {
            for (MobSpawnSettings.SpawnerData data : biome.value().getMobSettings().getMobs(category).unwrap()) {
               // Sea lions live on the shore, and leopard sharks visit its shallow water.
               boolean shoreAnimal = data.type == DwurdySharksModEntities.SEA_LION.get() || data.type == DwurdySharksModEntities.LEOPARD_SHARK.get();
               if (DwurdySharksConfig.isModEntity(data.type) && !(shoreAnimal && biome.is(DwurdySharksBiomeTags.SHALLOWS))) {
                  modTypes.add(BuiltInRegistries.ENTITY_TYPE.getKey(data.type));
               }
            }
         }
         if (!modTypes.isEmpty()) {
            if (biome.is(DwurdySharksBiomeTags.SHARK_SPAWNING_OCEANS)) {
               oceanSpawnBiomes++;
            } else {
               offenders.add(biome.key().location() + "=" + modTypes);
            }
         }
      }
      helper.assertTrue(offenders.isEmpty(), "mod natural spawn data present in biomes outside shark_spawning_oceans: " + offenders);
      helper.assertTrue(oceanSpawnBiomes > 0, "no shark_spawning_oceans biome carries mod spawn data; biome modifiers not applied");
      DwurdySharksMod.LOGGER.info("[spawn_biomes] {} ocean-tagged biomes carry mod spawn data, 0 offenders", oceanSpawnBiomes);
      helper.succeed();
   }

   @GameTest(template = "pool", batch = "dryout_once", timeoutTicks = 2000)
   public static void dryoutAppliesOnceAndDoesNotQueueWork(GameTestHelper helper) {
      detachConfigWatcher();
      exclusive(helper, 850, base -> dryoutAppliesOnceAndDoesNotQueueWorkImpl(helper, base));
   }

   private static void dryoutAppliesOnceAndDoesNotQueueWorkImpl(GameTestHelper helper, long base) {
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      sealArena(helper);
      BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
      BullSharkEntity shark = DwurdySharksModEntities.BULL_SHARK.get().create(level);
      shark.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
      shark.setPersistenceRequired();
      shark.setInvulnerable(true);
      level.addFreshEntity(shark);
      int[] firstDuration = new int[]{-1};
      helper.runAtTickTime(base + 700L, guarded(() -> {
         MobEffectInstance instance = shark.getEffect(DwurdySharksModMobEffects.DRYOUT_EFFECT.get());
         helper.assertTrue(shark.isAlive(), "beached shark died before the dryout observation window");
         helper.assertTrue(instance != null, "beached shark never received the dryout effect (600-tick delay elapsed); dryTicks="
            + shark.getPersistentData().getInt("dwurdysharks_dry_ticks") + " delay=" + DwurdySharksConfig.DRYOUT_DELAY_TICKS.get()
            + " inWater=" + shark.isInWaterOrBubble() + " tickCount=" + shark.tickCount + " pos=" + shark.blockPosition()
            + " effects=" + shark.getActiveEffects());
         firstDuration[0] = instance.getDuration();
         helper.assertTrue(firstDuration[0] < 600,
            "dryout effect duration " + firstDuration[0] + " should already be counting down at tick 700");
      }));
      helper.runAtTickTime(base + 800L, guardedEnd(() -> {
         MobEffectInstance instance = shark.getEffect(DwurdySharksModMobEffects.DRYOUT_EFFECT.get());
         helper.assertTrue(instance != null, "dryout effect expired before its duration elapsed");
         helper.assertTrue(instance.getDuration() < firstDuration[0],
            "dryout effect was re-applied instead of ticking down (duration " + instance.getDuration()
               + " vs earlier " + firstDuration[0] + ")");
         helper.succeed();
      }));
   }

   @GameTest(template = "pool", batch = "despawn", timeoutTicks = 200)
   public static void wildSharkDespawnsTamedDoesNot(GameTestHelper helper) {
      detachConfigWatcher();
      // Nether is unticked on GameTestServer, so the check is invoked directly — this also keeps
      // the test free of shared-overworld players placed by concurrent tests.
      ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
      helper.assertTrue(nether != null, "nether dimension unavailable");
      int prevDistance = DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.get();
      try {
         DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.set(64);
         BullSharkEntity wild = DwurdySharksModEntities.BULL_SHARK.get().create(nether);
         wild.moveTo(0.5, 70.0, 0.5, 0.0F, 0.0F);
         wild.setInvulnerable(true);
         nether.addFreshEntity(wild);
         NurseSharkEntity tamed = DwurdySharksModEntities.NURSE_SHARK.get().create(nether);
         tamed.moveTo(4.5, 70.0, 0.5, 0.0F, 0.0F);
         tamed.setInvulnerable(true);
         nether.addFreshEntity(tamed);
         ServerPlayer player = survivalPlayerAt(nether, 200.5, 70.0, 0.5);
         tamed.tame(player);
         helper.assertTrue(Despawn.isDespawnEligible(wild), "fresh wild shark not despawn-eligible");
         helper.assertTrue(!Despawn.isDespawnEligible(tamed), "tamed shark passed despawn eligibility");
         if (Despawn.isDespawnEligible(wild)) {
            Despawn.checkHardDespawn(wild);
         }
         if (Despawn.isDespawnEligible(tamed)) {
            Despawn.checkHardDespawn(tamed);
         }
         helper.assertTrue(wild.isRemoved(), "wild bull shark was not discarded at 200 blocks with hardDespawnDistanceBlocks=64");
         helper.assertTrue(!tamed.isRemoved() && tamed.isAlive(), "tamed nurse shark was discarded despite the exemption");
         player.discard();
         tamed.discard();
         helper.succeed();
      } finally {
         DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.set(prevDistance);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configSpeedMultiplierApplied(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      purgeModMobs(helper);
      double prev = DwurdySharksConfig.SHARK_SPEED_MULTIPLIER.get();
      try {
         DwurdySharksConfig.SHARK_SPEED_MULTIPLIER.set(1.0);
         BullSharkEntity control = spawnedShark(level, base);
         double baseSpeed = control.getAttributeValue(Attributes.MOVEMENT_SPEED);
         DwurdySharksConfig.SHARK_SPEED_MULTIPLIER.set(2.0);
         BullSharkEntity scaled = spawnedShark(level, base);
         double scaledSpeed = scaled.getAttributeValue(Attributes.MOVEMENT_SPEED);
         helper.assertTrue(Math.abs(scaledSpeed - baseSpeed * 2.0) < 1.0E-4,
            "MOVEMENT_SPEED " + scaledSpeed + " != 2x base " + baseSpeed + " at sharkSpeedMultiplier=2.0");
         helper.succeed();
      } finally {
         DwurdySharksConfig.SHARK_SPEED_MULTIPLIER.set(prev);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configSpeciesSpeedOverrideWins(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      purgeModMobs(helper);
      double prevGlobal = DwurdySharksConfig.SHARK_SPEED_MULTIPLIER.get();
      ForgeConfigSpec.DoubleValue bullOverride = DwurdySharksConfig.speciesSpeedMultiplierValue("bull_shark");
      helper.assertTrue(bullOverride != null, "movement.speciesMultiplier.bull_shark missing from config");
      double prevBull = bullOverride.get();
      try {
         DwurdySharksConfig.SHARK_SPEED_MULTIPLIER.set(1.0);
         BullSharkEntity control = spawnedShark(level, base);
         double baseSpeed = control.getAttributeValue(Attributes.MOVEMENT_SPEED);
         bullOverride.set(0.5);
         BullSharkEntity halved = spawnedShark(level, base);
         double halvedSpeed = halved.getAttributeValue(Attributes.MOVEMENT_SPEED);
         helper.assertTrue(Math.abs(halvedSpeed - baseSpeed * 0.5) < 1.0E-4,
            "bull_shark MOVEMENT_SPEED " + halvedSpeed + " != 0.5x base " + baseSpeed + " at speciesMultiplier=0.5");
         NurseSharkEntity nurse = DwurdySharksModEntities.NURSE_SHARK.get().create(level);
         nurse.moveTo(base.getX() + 2.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
         nurse.setPersistenceRequired();
         level.addFreshEntity(nurse);
         double nurseSpeed = nurse.getAttributeValue(Attributes.MOVEMENT_SPEED);
         helper.assertTrue(bullOverride.get() == 0.5 && Math.abs(nurseSpeed - nurse.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue()) < 1.0E-4,
            "nurse_shark speed " + nurseSpeed + " changed although only bull_shark override was set");
         helper.succeed();
      } finally {
         DwurdySharksConfig.SHARK_SPEED_MULTIPLIER.set(prevGlobal);
         bullOverride.set(prevBull);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configSpeciesHealthOverride(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      purgeModMobs(helper);
      ForgeConfigSpec.DoubleValue bullHealth = DwurdySharksConfig.speciesHealthOverrideValue("bull_shark");
      helper.assertTrue(bullHealth != null, "damage.speciesHealth.bull_shark missing from config");
      double prev = bullHealth.get();
      try {
         bullHealth.set(40.0);
         BullSharkEntity scaled = spawnedShark(level, base);
         double maxHealth = scaled.getAttributeValue(Attributes.MAX_HEALTH);
         helper.assertTrue(Math.abs(maxHealth - 40.0) < 1.0E-4,
            "bull_shark MAX_HEALTH " + maxHealth + " != configured override 40.0");
         helper.assertTrue(scaled.getHealth() <= scaled.getMaxHealth(),
            "health " + scaled.getHealth() + " exceeds overridden max " + scaled.getMaxHealth());
         helper.succeed();
      } finally {
         bullHealth.set(prev);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configSpeciesDamageOverrideScalesHits(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      purgeModMobs(helper);
      ForgeConfigSpec.DoubleValue bullDamage = DwurdySharksConfig.speciesDamageMultiplierValue("bull_shark");
      helper.assertTrue(bullDamage != null, "damage.speciesMultiplier.bull_shark missing from config");
      double prevSpecies = bullDamage.get();
      double prevGlobal = DwurdySharksConfig.SHARK_DAMAGE_MULTIPLIER.get();
      try {
         DwurdySharksConfig.SHARK_DAMAGE_MULTIPLIER.set(1.0);
         bullDamage.set(1.0);
         BullSharkEntity shark = spawnedShark(level, base);
         Pig pigA = EntityType.PIG.create(level);
         pigA.moveTo(base.getX() + 1.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
         pigA.setPersistenceRequired();
         level.addFreshEntity(pigA);
         float healthA = pigA.getHealth();
         pigA.hurt(level.damageSources().mobAttack(shark), 4.0F);
         float deltaA = healthA - pigA.getHealth();
         helper.assertTrue(deltaA > 0.0F, "control pig took no damage from shark mobAttack");

         bullDamage.set(0.5);
         Pig pigB = EntityType.PIG.create(level);
         pigB.moveTo(base.getX() + 2.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
         pigB.setPersistenceRequired();
         level.addFreshEntity(pigB);
         float healthB = pigB.getHealth();
         pigB.hurt(level.damageSources().mobAttack(shark), 4.0F);
         float deltaB = healthB - pigB.getHealth();
         helper.assertTrue(Math.abs(deltaB - deltaA * 0.5F) < 0.01F,
            "damage at speciesMultiplier=0.5 (" + deltaB + ") != half of " + deltaA);
         helper.succeed();
      } finally {
         bullDamage.set(prevSpecies);
         DwurdySharksConfig.SHARK_DAMAGE_MULTIPLIER.set(prevGlobal);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configModifiersIdempotentOnRejoin(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      purgeModMobs(helper);
      double prev = DwurdySharksConfig.SHARK_SPEED_MULTIPLIER.get();
      try {
         DwurdySharksConfig.SHARK_SPEED_MULTIPLIER.set(2.0);
         BullSharkEntity shark = spawnedShark(level, base);
         double firstJoin = shark.getAttributeValue(Attributes.MOVEMENT_SPEED);
         MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(shark, level));
         MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(shark, level));
         double afterRepost = shark.getAttributeValue(Attributes.MOVEMENT_SPEED);
         helper.assertTrue(Math.abs(afterRepost - firstJoin) < 1.0E-4,
            "MOVEMENT_SPEED stacked on repeated join: " + firstJoin + " -> " + afterRepost);
         helper.succeed();
      } finally {
         DwurdySharksConfig.SHARK_SPEED_MULTIPLIER.set(prev);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configItemEatingToggle(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      boolean prev = DwurdySharksConfig.ITEM_EATING_ENABLED.get();
      BullSharkEntity shark = DwurdySharksModEntities.BULL_SHARK.get().create(level);
      shark.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
      shark.setPersistenceRequired();
      shark.setNoAi(true);
      shark.setInvulnerable(true);
      shark.setNoGravity(true);
      level.addFreshEntity(shark);
      net.minecraft.world.entity.item.ItemEntity apple = new net.minecraft.world.entity.item.ItemEntity(
         level, base.getX() + 0.5, base.getY(), base.getZ() + 0.5,
         new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.APPLE));
      apple.setNoPickUpDelay();
      apple.setNoGravity(true);
      level.addFreshEntity(apple);
      try {
         // Drive the behaviour directly across every (tickCount + id) % 10 phase instead
         // of relying on entity tick timing — deterministic regardless of chunk ticking.
         DwurdySharksConfig.ITEM_EATING_ENABLED.set(false);
         for (int i = 0; i <= 10; i++) {
            shark.tickCount = i;
            EatDroppedFood.tick(shark);
         }
         helper.assertTrue(apple.isAlive(),
            "dropped apple was eaten while itemEatingEnabled=false");
         DwurdySharksConfig.ITEM_EATING_ENABLED.set(true);
         for (int i = 0; i <= 10; i++) {
            shark.tickCount = i;
            EatDroppedFood.tick(shark);
         }
         helper.assertTrue(!apple.isAlive(),
            "dropped apple survived direct eat calls next to an eater shark with itemEatingEnabled=true");
         helper.succeed();
      } finally {
         DwurdySharksConfig.ITEM_EATING_ENABLED.set(prev);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configBoatAttackDisabledByDefault(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 3, 2));
      BullSharkEntity shark = DwurdySharksModEntities.BULL_SHARK.get().create(level);
      shark.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
      shark.setPersistenceRequired();
      shark.setNoAi(true);
      shark.setInvulnerable(true);
      shark.setNoGravity(true);
      level.addFreshEntity(shark);
      shark.tick();
      net.minecraft.world.entity.vehicle.Boat boat = helper.spawn(EntityType.BOAT, 2, 5, 2);
      Pig passenger = helper.spawn(EntityType.PIG, 2, 6, 2);
      passenger.startRiding(boat);
      helper.assertTrue(passenger.isPassenger(), "passenger did not board the boat");
      boolean prev = DwurdySharksConfig.SHARKS_ATTACK_BOATS.get();
      try {
         DwurdySharksConfig.SHARKS_ATTACK_BOATS.set(false);
         for (int i = 0; i <= 20; i++) {
            shark.tickCount = i;
            BoatRamming.tick(shark);
         }
         helper.assertTrue(boat.isAlive() && boat.getDamage() <= 0.0F,
            "occupied boat was damaged while sharksAttackBoats=false");
         helper.succeed();
      } finally {
         DwurdySharksConfig.SHARKS_ATTACK_BOATS.set(prev);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configBoatAttackRamsOccupiedBoat(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 3, 2));
      BullSharkEntity shark = DwurdySharksModEntities.BULL_SHARK.get().create(level);
      shark.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
      shark.setPersistenceRequired();
      shark.setNoAi(true);
      shark.setInvulnerable(true);
      shark.setNoGravity(true);
      level.addFreshEntity(shark);
      shark.tick();
      net.minecraft.world.entity.vehicle.Boat boat = helper.spawn(EntityType.BOAT, 2, 5, 2);
      Pig passenger = helper.spawn(EntityType.PIG, 2, 6, 2);
      passenger.startRiding(boat);
      helper.assertTrue(passenger.isPassenger(), "passenger did not board the boat");
      boolean prev = DwurdySharksConfig.SHARKS_ATTACK_BOATS.get();
      try {
         DwurdySharksConfig.SHARKS_ATTACK_BOATS.set(true);
         shark.tickCount = -shark.getId();
         BoatRamming.tick(shark);
         helper.assertTrue(boat.getDamage() > 0.0F,
            "tick() at an aligned tick phase did not damage an occupied boat with sharksAttackBoats=true");
         int calls = 0;
         while (boat.isAlive() && calls++ < 40) {
            BoatRamming.ram(shark, true);
         }
         helper.assertTrue(!boat.isAlive(), "occupied boat survived " + calls + " direct ram calls");
         helper.succeed();
      } finally {
         DwurdySharksConfig.SHARKS_ATTACK_BOATS.set(prev);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configBoatAttackIgnoresEmptyBoat(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 3, 2));
      BullSharkEntity shark = DwurdySharksModEntities.BULL_SHARK.get().create(level);
      shark.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
      shark.setPersistenceRequired();
      shark.setNoAi(true);
      shark.setInvulnerable(true);
      shark.setNoGravity(true);
      level.addFreshEntity(shark);
      shark.tick();
      net.minecraft.world.entity.vehicle.Boat boat = helper.spawn(EntityType.BOAT, 2, 5, 2);
      boolean prev = DwurdySharksConfig.SHARKS_ATTACK_BOATS.get();
      try {
         DwurdySharksConfig.SHARKS_ATTACK_BOATS.set(true);
         for (int i = 0; i < 10; i++) {
            BoatRamming.ram(shark, true);
         }
         helper.assertTrue(boat.isAlive() && boat.getDamage() <= 0.0F,
            "unoccupied boat was attacked with sharksAttackBoats=true");
         helper.succeed();
      } finally {
         DwurdySharksConfig.SHARKS_ATTACK_BOATS.set(prev);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configBoatAttackTamedSharkExempt(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 3, 2));
      NurseSharkEntity shark = DwurdySharksModEntities.NURSE_SHARK.get().create(level);
      shark.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
      shark.setPersistenceRequired();
      shark.setNoAi(true);
      shark.setInvulnerable(true);
      shark.setNoGravity(true);
      shark.setTame(true);
      level.addFreshEntity(shark);
      shark.tick();
      net.minecraft.world.entity.vehicle.Boat boat = helper.spawn(EntityType.BOAT, 2, 5, 2);
      Pig passenger = helper.spawn(EntityType.PIG, 2, 6, 2);
      passenger.startRiding(boat);
      helper.assertTrue(passenger.isPassenger(), "passenger did not board the boat");
      boolean prev = DwurdySharksConfig.SHARKS_ATTACK_BOATS.get();
      try {
         DwurdySharksConfig.SHARKS_ATTACK_BOATS.set(true);
         for (int i = 0; i < 10; i++) {
            BoatRamming.ram(shark, true);
         }
         helper.assertTrue(boat.isAlive() && boat.getDamage() <= 0.0F,
            "tamed shark attacked an occupied boat with sharksAttackBoats=true");
         helper.succeed();
      } finally {
         DwurdySharksConfig.SHARKS_ATTACK_BOATS.set(prev);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configBoatAttackChestBoat(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 3, 2));
      BullSharkEntity shark = DwurdySharksModEntities.BULL_SHARK.get().create(level);
      shark.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
      shark.setPersistenceRequired();
      shark.setNoAi(true);
      shark.setInvulnerable(true);
      shark.setNoGravity(true);
      level.addFreshEntity(shark);
      shark.tick();
      net.minecraft.world.entity.vehicle.Boat chestBoat = helper.spawn(EntityType.CHEST_BOAT, 2, 5, 2);
      Pig passenger = helper.spawn(EntityType.PIG, 2, 6, 2);
      passenger.startRiding(chestBoat);
      helper.assertTrue(passenger.isPassenger(), "passenger did not board the chest boat");
      boolean prev = DwurdySharksConfig.SHARKS_ATTACK_BOATS.get();
      try {
         DwurdySharksConfig.SHARKS_ATTACK_BOATS.set(true);
         for (int i = 0; i < 10 && chestBoat.isAlive(); i++) {
            BoatRamming.ram(shark, true);
         }
         helper.assertTrue(chestBoat.getDamage() > 0.0F || !chestBoat.isAlive(),
            "occupied chest boat was never damaged with sharksAttackBoats=true");
         helper.succeed();
      } finally {
         DwurdySharksConfig.SHARKS_ATTACK_BOATS.set(prev);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 200)
   public static void configAggroRangeMultiplierApplied(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      purgeModMobs(helper);
      double prev = DwurdySharksConfig.AGGRO_FOLLOW_RANGE_MULTIPLIER.get();
      try {
         DwurdySharksConfig.AGGRO_FOLLOW_RANGE_MULTIPLIER.set(1.0);
         BullSharkEntity control = spawnedShark(level, base);
         double baseRange = control.getAttributeValue(Attributes.FOLLOW_RANGE);
         DwurdySharksConfig.AGGRO_FOLLOW_RANGE_MULTIPLIER.set(2.0);
         BullSharkEntity scaled = spawnedShark(level, base);
         double scaledRange = scaled.getAttributeValue(Attributes.FOLLOW_RANGE);
         helper.assertTrue(Math.abs(scaledRange - baseRange * 2.0) < 1.0E-4,
            "FOLLOW_RANGE " + scaledRange + " != 2x base " + baseRange + " at aggroFollowRangeMultiplier=2.0");
         helper.succeed();
      } finally {
         DwurdySharksConfig.AGGRO_FOLLOW_RANGE_MULTIPLIER.set(prev);
      }
   }

   private static BullSharkEntity spawnedShark(ServerLevel level, BlockPos pos) {
      BullSharkEntity shark = DwurdySharksModEntities.BULL_SHARK.get().create(level);
      shark.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
      shark.setPersistenceRequired();
      level.addFreshEntity(shark);
      return shark;
   }

   @GameTest(template = "pool", batch = "global_cap", timeoutTicks = 400)
   public static void globalCapBoundsWholeDimension(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      GameRules rules = level.getGameRules();
      int prevGlobal = rules.getInt(DwurdySharksModGameRules.AMBIENT_FISH_GLOBAL_CAP);
      int prevLocal = rules.getInt(DwurdySharksModGameRules.AMBIENT_FISH_LOCAL_CAP);
      boolean prevManual = rules.getBoolean(DwurdySharksModGameRules.ENFORCE_CAP_FOR_MANUAL_SPAWNS);
      int prevConfig = DwurdySharksConfig.AMBIENT_FISH_GLOBAL_CAP.get();
      rules.getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS).set(false, level.getServer());
      fillPool(helper);
      BlockPos base = helper.absolutePos(new BlockPos(2, 2, 2));
      try {
         rules.getRule(DwurdySharksModGameRules.AMBIENT_FISH_LOCAL_CAP).set(0, level.getServer());
         int baselineFish = countTaggedEntities(level, DwurdySharksEntityTypeTags.AMBIENT_FISH);
         rules.getRule(DwurdySharksModGameRules.AMBIENT_FISH_GLOBAL_CAP).set(baselineFish + 6, level.getServer());
         int admitted = 0;
         for (int i = 0; i < 10; i++) {
            if (spawnAdmitted(DwurdySharksModEntities.KRILL.get(), level, base, MobSpawnType.NATURAL) != null) {
               admitted++;
            }
         }
         helper.assertTrue(admitted == 6,
            "expected plateau at dwurdySharksAmbientFishGlobalCap=" + (baselineFish + 6) + " (baseline " + baselineFish
               + ") with local cap disabled, but " + admitted + " of 10 were admitted");
         rules.getRule(DwurdySharksModGameRules.ENFORCE_CAP_FOR_MANUAL_SPAWNS).set(true, level.getServer());
         helper.assertTrue(spawnAdmitted(DwurdySharksModEntities.KRILL.get(), level, base, MobSpawnType.COMMAND) == null,
            "manual /summon spawn admitted past the global cap while dwurdySharksEnforceCapForManualSpawns=true");
         rules.getRule(DwurdySharksModGameRules.ENFORCE_CAP_FOR_MANUAL_SPAWNS).set(false, level.getServer());
         helper.assertTrue(spawnAdmitted(DwurdySharksModEntities.KRILL.get(), level, base, MobSpawnType.COMMAND) != null,
            "manual /summon spawn refused at global cap while dwurdySharksEnforceCapForManualSpawns=false");
         rules.getRule(DwurdySharksModGameRules.ENFORCE_CAP_FOR_MANUAL_SPAWNS).set(true, level.getServer());
         int baselineFish2 = countTaggedEntities(level, DwurdySharksEntityTypeTags.AMBIENT_FISH);
         rules.getRule(DwurdySharksModGameRules.AMBIENT_FISH_GLOBAL_CAP).set(-1, level.getServer());
         DwurdySharksConfig.AMBIENT_FISH_GLOBAL_CAP.set(baselineFish2 + 3);
         int configAdmitted = 0;
         for (int i = 0; i < 6; i++) {
            if (spawnAdmitted(DwurdySharksModEntities.KRILL.get(), level, base, MobSpawnType.NATURAL) != null) {
               configAdmitted++;
            }
         }
         helper.assertTrue(configAdmitted == 3,
            "gamerule -1 should inherit config cap " + (baselineFish2 + 3) + ", but " + configAdmitted
               + " of 6 were admitted");
         helper.succeed();
      } finally {
         rules.getRule(DwurdySharksModGameRules.AMBIENT_FISH_GLOBAL_CAP).set(prevGlobal, level.getServer());
         rules.getRule(DwurdySharksModGameRules.AMBIENT_FISH_LOCAL_CAP).set(prevLocal, level.getServer());
         rules.getRule(DwurdySharksModGameRules.ENFORCE_CAP_FOR_MANUAL_SPAWNS).set(prevManual, level.getServer());
         DwurdySharksConfig.AMBIENT_FISH_GLOBAL_CAP.set(prevConfig);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 2000)
   public static void configDryoutTimings(GameTestHelper helper) {
      detachConfigWatcher();
      exclusive(helper, 150, base -> configDryoutTimingsImpl(helper, base));
   }

   private static void configDryoutTimingsImpl(GameTestHelper helper, long base) {
      ServerLevel level = helper.getLevel();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      sealArena(helper);
      int prevDelay = DwurdySharksConfig.DRYOUT_DELAY_TICKS.get();
      int prevDuration = DwurdySharksConfig.DRYOUT_DURATION_TICKS.get();
      BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
      DwurdySharksConfig.DRYOUT_DELAY_TICKS.set(20);
      DwurdySharksConfig.DRYOUT_DURATION_TICKS.set(100);
      BullSharkEntity shark = DwurdySharksModEntities.BULL_SHARK.get().create(level);
      shark.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
      shark.setPersistenceRequired();
      shark.setInvulnerable(true);
      level.addFreshEntity(shark);
      // A 1.20.1 GameTestInfo stops running scheduled callbacks once the test is done, so the
      // restore must happen before succeed() and on every failure path, never at a later tick.
      Runnable restore = () -> {
         DwurdySharksConfig.DRYOUT_DELAY_TICKS.set(prevDelay);
         DwurdySharksConfig.DRYOUT_DURATION_TICKS.set(prevDuration);
      };
      helper.runAtTickTime(base + 60L, guarded(() -> {
         if (!shark.hasEffect(DwurdySharksModMobEffects.DRYOUT_EFFECT.get())) {
            restore.run();
         }
         helper.assertTrue(shark.hasEffect(DwurdySharksModMobEffects.DRYOUT_EFFECT.get()),
            "beached shark lacked dryout effect 40 ticks after configured 20-tick delay");
         shark.discard();
         DwurdySharksConfig.DRYOUT_DELAY_TICKS.set(0);
         BullSharkEntity disabled = DwurdySharksModEntities.BULL_SHARK.get().create(level);
         disabled.moveTo(pos.getX() + 2.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
         disabled.setPersistenceRequired();
         disabled.setInvulnerable(true);
         level.addFreshEntity(disabled);
         helper.runAtTickTime(base + 120L, guardedEnd(() -> {
            restore.run();
            helper.assertTrue(!disabled.hasEffect(DwurdySharksModMobEffects.DRYOUT_EFFECT.get()),
               "dryoutDelayTicks=0 still applied the dryout effect");
            helper.succeed();
         }));
      }));
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 400)
   public static void configDespawnDistance(GameTestHelper helper) {
      detachConfigWatcher();
      helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
      int prevDistance = DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.get();
      try {
         // Nether is unticked and player-free on GameTestServer — distance is exercised via
         // direct checks so concurrent overworld players cannot interfere.
         ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
         helper.assertTrue(nether != null, "nether dimension unavailable");
         DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.set(64);
         BullSharkEntity nearShark = DwurdySharksModEntities.BULL_SHARK.get().create(nether);
         nearShark.moveTo(0.5, 70.0, 4.5, 0.0F, 0.0F);
         nearShark.setInvulnerable(true);
         nether.addFreshEntity(nearShark);
         BullSharkEntity farShark = DwurdySharksModEntities.BULL_SHARK.get().create(nether);
         farShark.moveTo(0.5, 70.0, 200.5, 0.0F, 0.0F);
         farShark.setInvulnerable(true);
         nether.addFreshEntity(farShark);
         ServerPlayer player = survivalPlayerAt(nether, 0.5, 70.0, 0.5);
         Despawn.checkHardDespawn(nearShark);
         helper.assertTrue(!nearShark.isRemoved(), "shark discarded while a player was within the despawn distance");
         Despawn.checkHardDespawn(farShark);
         helper.assertTrue(farShark.isRemoved(), "shark not discarded at 200 blocks with hardDespawnDistanceBlocks=64");
         DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.set(256);
         BullSharkEntity farShark2 = DwurdySharksModEntities.BULL_SHARK.get().create(nether);
         farShark2.moveTo(0.5, 70.0, 200.5, 0.0F, 0.0F);
         farShark2.setInvulnerable(true);
         nether.addFreshEntity(farShark2);
         Despawn.checkHardDespawn(farShark2);
         helper.assertTrue(!farShark2.isRemoved(), "shark discarded at 200 blocks although distance was raised to 256");
         player.discard();
         nearShark.discard();
         farShark2.discard();
         helper.succeed();
      } finally {
         DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.set(prevDistance);
      }
   }

   @GameTest(template = "pool", batch = "config", timeoutTicks = 400)
   public static void configDespawnNoPlayers(GameTestHelper helper) {
      detachConfigWatcher();
      ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
      helper.assertTrue(nether != null, "nether dimension unavailable");
      int prevDistance = DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.get();
      try {
         DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.set(64);
         BullSharkEntity wild = DwurdySharksModEntities.BULL_SHARK.get().create(nether);
         wild.moveTo(0.5, 70.0, 0.5, 0.0F, 0.0F);
         wild.setInvulnerable(true);
         nether.addFreshEntity(wild);
         helper.assertTrue(nether.players().isEmpty(), "a player is in the nether; no-player precondition not met");
         for (int i = 0; i < 5; i++) {
            Despawn.checkHardDespawn(wild);
         }
         helper.assertTrue(!wild.isRemoved() && wild.isAlive(),
            "wild bull shark was discarded with no players online; hard despawn must require a player in the dimension");
         wild.discard();
         helper.succeed();
      } finally {
         DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.set(prevDistance);
      }
   }

   private static void scheduleEvery(GameTestHelper helper, long intervalTicks, Runnable task) {
      task.run();
      scheduleNext(helper, intervalTicks, task);
   }

   private static void scheduleNext(GameTestHelper helper, long intervalTicks, Runnable task) {
      helper.runAfterDelay(intervalTicks, () -> {
         task.run();
         scheduleNext(helper, intervalTicks, task);
      });
   }

   private static double tickAvgMs(ServerLevel level) {
      return level.getServer().getAverageTickTime();
   }

   private static double tickP95Ms(ServerLevel level) {
      long[] sorted = java.util.Arrays.stream(level.getServer().tickTimes).filter(v -> v > 0).sorted().toArray();
      if (sorted.length == 0) {
         return 0.0;
      }
      return sorted[Math.min(sorted.length - 1, (int) Math.ceil(sorted.length * 0.95) - 1)] / 1_000_000.0;
   }

   private static String fmt(double value) {
      return String.format(Locale.ROOT, "%.2f", value);
   }

   /** GameTestHelper.getBounds() is private on 1.20.1; every test here uses the 8x5x8 "pool" template unrotated. */
   private static AABB bounds(GameTestHelper helper) {
      return new AABB(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(8, 5, 8)));
   }

   private static int countModEntities(ServerLevel level, AABB box) {
      return level.getEntitiesOfClass(Mob.class, box,
         e -> DwurdySharksConfig.isModEntity(e.getType())).size();
   }

   private static int countLargeSharks(ServerLevel level, AABB box) {
      return level.getEntitiesOfClass(Mob.class, box,
         e -> e.isAlive() && e.getType().is(DwurdySharksEntityTypeTags.LARGE_SHARKS)).size();
   }

   private static int purgeModMobs(GameTestHelper helper) {
      List<Mob> strays = helper.getLevel().getEntitiesOfClass(Mob.class, bounds(helper).inflate(4.0),
         e -> DwurdySharksConfig.isModEntity(e.getType()));
      strays.forEach(Entity::discard);
      return strays.size();
   }

   private static int countTaggedEntities(ServerLevel level, TagKey<EntityType<?>> tag) {
      int count = 0;
      for (Entity e : level.getEntities().getAll()) {
         if (e.getType().is(tag) && !isCapExempt(e)) {
            count++;
         }
      }
      return count;
   }

   private static boolean isCapExempt(Entity e) {
      if (e instanceof net.minecraft.world.entity.TamableAnimal tamable && tamable.isTame()) {
         return true;
      }
      return e.hasCustomName() || (e instanceof Mob mob && mob.isPersistenceRequired());
   }

   /**
    * Tick-time budgets are calibrated for a desktop CPU. Shared CI runners (2 vCPUs, noisy
    * neighbours) run the same server 2-3x slower, so CI passes -Dsharks.tickBudgetScale to keep
    * the budget meaningful as a regression guard there without lowering it for local runs.
    */
   private static double tickBudget(double desktopMs) {
      double scale = 1.0;
      try {
         scale = Double.parseDouble(System.getProperty("sharks.tickBudgetScale", "1.0"));
      } catch (NumberFormatException ignored) {
      }
      return desktopMs * Math.max(1.0, scale);
   }

   private static final java.util.concurrent.atomic.AtomicBoolean CONFIG_WATCHER_DETACHED = new java.util.concurrent.atomic.AtomicBoolean();

   /**
    * Forge 1.20.1 opens mod configs with night-config autosave plus a FileWatcher, so every
    * ConfigValue.set() a test makes is written to disk and then re-read on the watcher thread.
    * With tests flipping values concurrently, a late reload can restore a stale value (or read a
    * half-written file: "Table ... has been declared twice"). NeoForge 1.21.1 does not autosave,
    * which is what these tests were written against, so detach the watcher for the test run.
    */
   private static void detachConfigWatcher() {
      if (CONFIG_WATCHER_DETACHED.compareAndSet(false, true)) {
         for (net.minecraftforge.fml.config.ModConfig config : net.minecraftforge.fml.config.ConfigTracker.INSTANCE.configSets()
            .get(net.minecraftforge.fml.config.ModConfig.Type.SERVER)) {
            if (DwurdySharksMod.MODID.equals(config.getModId())) {
               com.electronwill.nightconfig.core.file.FileWatcher.defaultInstance().removeWatch(config.getFullPath());
            }
         }
      }
   }

   /**
    * EntityType.spawn on 1.20.1 returns the mob even when MobSpawnEvent.FinalizeSpawn
    * cancelled it (Forge then refuses it in EntityJoinLevelEvent). 1.21.1 returns null in
    * that case, so this helper restores that contract: null unless the mob joined the level.
    */
   @Nullable
   static <T extends Entity> T spawnAdmitted(EntityType<T> type, ServerLevel level, BlockPos pos, MobSpawnType reason) {
      T entity = type.spawn(level, pos, reason);
      if (entity == null || entity.isRemoved() || !entity.isAddedToWorld()) {
         return null;
      }
      return entity;
   }

   private static void fillTestBiome(GameTestHelper helper, ResourceKey<Biome> key) {
      fillTestBiome(helper, key, bounds(helper));
   }

   static void fillTestBiome(GameTestHelper helper, ResourceKey<Biome> key, AABB volume) {
      ServerLevel level = helper.getLevel();
      Holder.Reference<Biome> biome = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(key);
      // Biome reads jitter +-1 quart (~4 blocks) around the query position, so the fill
      // must extend past the test volume; fill() rejects unloaded chunks, so pull the
      // expanded region into memory first.
      AABB bounds = volume.inflate(8.0D);
      // The test floor sits a few blocks above the world bottom, so clamp to the build
      // height: /fillbiome rejects positions outside the world and returns 0.
      BlockPos min = BlockPos.containing(bounds.minX, Math.max(bounds.minY, level.getMinBuildHeight()), bounds.minZ);
      BlockPos max = BlockPos.containing(bounds.maxX - 1.0D, Math.min(bounds.maxY - 1.0D, level.getMaxBuildHeight() - 1), bounds.maxZ - 1.0D);
      for (int cx = min.getX() >> 4; cx <= max.getX() >> 4; cx++) {
         for (int cz = min.getZ() >> 4; cz <= max.getZ() >> 4; cz++) {
            level.getChunk(cx, cz);
         }
      }
      // FillBiomeCommand.fill is private on 1.20.1, so run the command itself.
      String command = String.format(Locale.ROOT, "fillbiome %d %d %d %d %d %d %s",
         min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ(), biome.key().location());
      int filled = level.getServer().getCommands().performPrefixedCommand(
         level.getServer().createCommandSourceStack().withLevel(level).withPermission(4).withSuppressedOutput(), command);
      helper.assertTrue(filled > 0, "biome fill failed for " + key.location() + ": /" + command + " returned " + filled);
   }

   /**
    * Seals the 8x8x8 template with a stone shell (floor y=0, walls x/z=0 and 5, ceiling y=6).
    * Adjacent GameTest structures sit only ~5 blocks apart, so unsealed water flows into the
    * gap and entities drift or fall between tests — this shell makes every test self-contained.
    */
   private static void sealArena(GameTestHelper helper) {
      for (int x = 0; x <= 5; x++) {
         for (int z = 0; z <= 5; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE.defaultBlockState());
            helper.setBlock(new BlockPos(x, 6, z), Blocks.STONE.defaultBlockState());
         }
      }
      for (int y = 1; y <= 5; y++) {
         for (int i = 0; i <= 5; i++) {
            helper.setBlock(new BlockPos(i, y, 0), Blocks.STONE.defaultBlockState());
            helper.setBlock(new BlockPos(i, y, 5), Blocks.STONE.defaultBlockState());
            helper.setBlock(new BlockPos(0, y, i), Blocks.STONE.defaultBlockState());
            helper.setBlock(new BlockPos(5, y, i), Blocks.STONE.defaultBlockState());
         }
      }
   }

   static void fillPool(GameTestHelper helper) {
      sealArena(helper);
      for (int x = 1; x <= 4; x++) {
         for (int z = 1; z <= 4; z++) {
            for (int y = 1; y <= 4; y++) {
               helper.setBlock(new BlockPos(x, y, z), Blocks.WATER.defaultBlockState());
            }
         }
      }
   }

   static ServerPlayer placeSurvivalPlayer(GameTestHelper helper, int x, int y, int z) {
      BlockPos pos = helper.absolutePos(new BlockPos(x, y, z));
      return survivalPlayerAt(helper.getLevel(), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
   }

   static ServerPlayer survivalPlayerAt(ServerLevel level, double x, double y, double z) {
      ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "gametest-player")) {
         @Override
         public boolean isSpectator() {
            return false;
         }

         @Override
         public boolean isCreative() {
            return false;
         }
      };
      // Drop outbound packets. An EmbeddedChannel keeps every written message in its outbound
      // queue, and on 1.20.1 Forge's modded-entity spawn packet (PlayMessages.SpawnEntity) holds
      // the Entity itself, so this fake player would pin every shark it ever saw in memory.
      Connection connection = new Connection(PacketFlow.SERVERBOUND) {
         @Override
         public void send(net.minecraft.network.protocol.Packet<?> packet, @Nullable net.minecraft.network.PacketSendListener listener) {
         }
      };
      new EmbeddedChannel(connection);
      player.connection = new ServerGamePacketListenerImpl(level.getServer(), connection, player);
      level.addNewPlayer(player);
      player.moveTo(x, y, z, 0.0F, 0.0F);
      return player;
   }
}
