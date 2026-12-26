package net.mcreator.sharks.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.mcreator.sharks.command.ConfigKeys;
import net.mcreator.sharks.entity.BullSharkEntity;
import net.mcreator.sharks.entity.NurseSharkEntity;
import net.mcreator.sharks.init.DwurdySharksModBlocks;
import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.mcreator.sharks.init.DwurdySharksModGameRules;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.mcreator.sharks.procedures.AggressiveSharksProcedureProcedure;
import net.mcreator.sharks.procedures.BullSharkRightClickedOnEntityProcedure;
import net.mcreator.sharks.procedures.ConfigAttributeProcedure;
import net.mcreator.sharks.procedures.LandMineProcedure;
import net.mcreator.sharks.procedures.SharkLootProcedure;
import net.mcreator.sharks.procedures.SharkToothClubLivingEntityIsHitWithToolProcedure;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;

/** The settings of 1.6.0, the command that changes them, and the loot tables that replaced fixed drops. */
public class CustomizationGameTests {
   private static final String BATCH = "customization";

   /** Runs a command the way the console does; throws when the command is refused. */
   private static int run(GameTestHelper helper, String command) throws CommandSyntaxException {
      return run(helper, helper.getLevel().getServer().createCommandSourceStack().withSuppressedOutput(), command);
   }

   private static int run(GameTestHelper helper, CommandSourceStack source, String command) throws CommandSyntaxException {
      return helper.getLevel().getServer().getCommands().getDispatcher().execute("dwurdysharks config " + command, source);
   }

   private static void assertRefused(GameTestHelper helper, String command) {
      try {
         run(helper, command);
      } catch (CommandSyntaxException expected) {
         return;
      }
      helper.fail("accepted: " + command);
   }

   private interface Body {
      void run() throws CommandSyntaxException;
   }

   /** Applies the settings by command, runs the body in the same tick and puts the defaults back. */
   private static void with(GameTestHelper helper, Map<String, String> settings, Body body) throws CommandSyntaxException {
      try {
         for (Map.Entry<String, String> setting : settings.entrySet()) {
            run(helper, "set " + setting.getKey() + " " + setting.getValue());
         }
         body.run();
      } finally {
         for (String key : settings.keySet()) {
            run(helper, "reset " + key);
         }
      }
   }

   private static <T extends Entity> T create(GameTestHelper helper, EntityType<T> type) {
      BlockPos pos = helper.absolutePos(new BlockPos(3, 2, 3));
      T entity = type.create(helper.getLevel(), EntitySpawnReason.LOAD);
      entity.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
      return entity;
   }

   private static <T extends Entity> T spawn(GameTestHelper helper, EntityType<T> type) {
      T entity = create(helper, type);
      helper.getLevel().addFreshEntity(entity);
      return entity;
   }

   private static AABB area(GameTestHelper helper) {
      return new AABB(helper.absolutePos(new BlockPos(3, 2, 3))).inflate(6.0);
   }

   /** Counts the lying items by id and picks them up. */
   private static Map<Item, Integer> collect(GameTestHelper helper) {
      Map<Item, Integer> found = new LinkedHashMap<>();
      for (ItemEntity item : helper.getLevel().getEntitiesOfClass(ItemEntity.class, area(helper))) {
         found.merge(item.getItem().getItem(), item.getItem().getCount(), Integer::sum);
         item.discard();
      }
      return found;
   }

   private static int wound(LivingEntity entity) {
      MobEffectInstance bleeding = entity.getEffect(DwurdySharksModMobEffects.BLEEDING);
      return bleeding == null ? 0 : bleeding.getDuration();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void defaultsKeepTheOldBehaviour(GameTestHelper helper) {
      Map<String, Object> expected = new LinkedHashMap<>();
      expected.put("spawning.blockedDimensions", List.of());
      expected.put("behavior.mobsBreakBlocks", true);
      expected.put("landMine.enabled", true);
      expected.put("landMine.breaksBlocks", true);
      expected.put("landMine.power", 3.5);
      expected.put("landMine.fuseTicks", 11);
      expected.put("bleeding.enabled", true);
      expected.put("bleeding.playersBleed", true);
      expected.put("bleeding.damagePerHit", 1.0);
      expected.put("bleeding.damageIntervalSeconds", 3);
      expected.put("bleeding.scentRangeBlocks", 12);
      expected.put("bleeding.biteSeconds", 10);
      expected.put("bleeding.reflectedSeconds", 5);
      expected.put("bleeding.weaponSeconds", 12);
      expected.put("bleeding.jawsSeconds", 20);
      expected.put("parasite.enabled", true);
      expected.put("parasite.attachedSeconds", 10);
      expected.put("feeding.enabled", true);
      expected.put("feeding.cooldownSeconds", 300);
      expected.put("feeding.nurseSharkCooldownSeconds", 30);
      expected.put("feeding.bonusDurationPercent", 100);
      expected.put("taming.enabled", true);
      expected.put("taming.chanceOneIn", 3);
      expected.put("weapons.homingRangeBlocks", 15);
      expected.put("sharkPlushTrade.enabled", true);
      expected.put("sharkPlushTrade.emeralds", 29);
      expected.forEach((path, value) -> {
         ConfigKeys.Key key = ConfigKeys.find(path);
         helper.assertTrue(key != null && key.spec().getDefault().equals(value), path + " does not default to " + value);
      });
      for (ConfigKeys.Key key : ConfigKeys.all()) {
         if (key.path().startsWith("behavior.huntsPlayers.")) {
            helper.assertTrue(Boolean.TRUE.equals(key.spec().getDefault()), key.path() + " does not default to true");
         }
      }
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 200)
   public static void commandChangesEverySetting(GameTestHelper helper) throws CommandSyntaxException {
      helper.assertTrue(ConfigKeys.all().size() > 130, "only " + ConfigKeys.all().size() + " settings found");
      for (ConfigKeys.Key key : ConfigKeys.all()) {
         Object initial = key.spec().getDefault();
         String other = initial instanceof Boolean flag ? String.valueOf(!flag)
            : initial instanceof Integer number ? String.valueOf(key.spec().test(number + 1) ? number + 1 : number - 1)
            : initial instanceof Double number ? String.valueOf(number + 0.5)
            : "minecraft:the_end";
         run(helper, "set " + key.path() + " " + other);
         helper.assertTrue(key.isChanged(), key.path() + " did not change to " + other);
         run(helper, "get " + key.path());
         run(helper, "reset " + key.path());
         helper.assertTrue(!key.isChanged(), key.path() + " did not go back to its default");
      }
      for (String group : ConfigKeys.groups()) {
         helper.assertTrue(run(helper, "list " + group) > 0, "empty group " + group);
      }
      helper.assertTrue(run(helper, "list") == 0, "the overview reports changes although all were reset");
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void commandRefusesWhatDoesNotFit(GameTestHelper helper) throws CommandSyntaxException {
      for (String command : List.of("set landMine.power 21", "set landMine.power NaN", "set landMine.power strong", "set landMine.enabled yes",
         "set nothing 1", "get enabled", "set configVersion 9", "list nothing", "add landMine.power 2",
         "add spawning.blockedDimensions Not An Id", "remove spawning.blockedDimensions minecraft:the_end")) {
         assertRefused(helper, command);
      }
      helper.assertTrue(run(helper, "get power") == 3, "a unique last name part is not accepted as short form");
      ServerPlayer visitor = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 4);
      try {
         run(helper, visitor.createCommandSourceStack().withSuppressedOutput(), "get landMine.power");
         helper.fail("a player who is no operator can use the command");
      } catch (CommandSyntaxException expected) {
         // The command does not exist for them.
      }
      run(helper, visitor.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER).withSuppressedOutput(), "get landMine.power");
      visitor.discard();
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void blockedDimensionStopsOnlyNaturalSpawns(GameTestHelper helper) throws CommandSyntaxException {
      ServerLevel level = helper.getLevel();
      BlockPos pos = helper.absolutePos(new BlockPos(3, 2, 3));
      String here = level.dimension().identifier().toString();
      run(helper, "add spawning.blockedDimensions " + here);
      try {
         assertRefused(helper, "add spawning.blockedDimensions " + here);
         helper.assertTrue(DwurdySharksModEntities.THALASSOGER.get().spawn(level, pos, EntitySpawnReason.NATURAL) == null,
            "spawned in a blocked dimension");
         Entity summoned = DwurdySharksModEntities.THALASSOGER.get().spawn(level, pos, EntitySpawnReason.COMMAND);
         helper.assertTrue(summoned != null, "a manual spawn was refused");
         summoned.discard();
      } finally {
         run(helper, "remove spawning.blockedDimensions " + here);
      }
      Entity natural = DwurdySharksModEntities.THALASSOGER.get().spawn(level, pos, EntitySpawnReason.NATURAL);
      helper.assertTrue(natural != null, "natural spawns did not come back");
      natural.discard();
      helper.succeed();
   }

   @SharkTest(batch = "stability_mine", timeoutTicks = 100)
   public static void landMineCanSpareBlocksOrStaySilent(GameTestHelper helper) throws CommandSyntaxException {
      ServerLevel level = helper.getLevel();
      BlockPos pos = new BlockPos(3, 3, 3);
      BlockPos wall = new BlockPos(4, 3, 3);
      helper.setBlock(pos.below(), Blocks.OBSIDIAN);
      helper.setBlock(wall, Blocks.DIRT);
      with(helper, Map.of("landMine.enabled", "false"), () -> {
         helper.setBlock(pos, DwurdySharksModBlocks.LAND_MINE.get());
         LandMineProcedure.trigger(level, helper.absolutePos(pos));
         helper.assertBlockPresent(DwurdySharksModBlocks.LAND_MINE.get(), pos);
         helper.setBlock(pos, DwurdySharksModBlocks.LAND_MINE_PRIMED.get());
         LandMineProcedure.detonate(level, helper.absolutePos(pos));
         helper.assertBlockPresent(DwurdySharksModBlocks.LAND_MINE.get(), pos);
         helper.assertBlockPresent(Blocks.DIRT, wall);
      });
      with(helper, Map.of("landMine.breaksBlocks", "false"), () -> {
         Cow cow = spawn(helper, EntityType.COW);
         LandMineProcedure.detonate(level, helper.absolutePos(pos));
         helper.assertBlockPresent(Blocks.DIRT, wall);
         helper.assertTrue(cow.getHealth() < cow.getMaxHealth(), "the explosion hurt nobody");
         cow.discard();
      });
      LandMineProcedure.detonate(level, helper.absolutePos(pos));
      helper.assertBlockNotPresent(Blocks.DIRT, wall);
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void bleedingFollowsTheConfig(GameTestHelper helper) throws CommandSyntaxException {
      Cow cow = spawn(helper, EntityType.COW);
      Runnable club = () -> {
         cow.removeAllEffects();
         SharkToothClubLivingEntityIsHitWithToolProcedure.execute(helper.getLevel(), 0.0, 0.0, 0.0, cow);
      };
      club.run();
      helper.assertTrue(wound(cow) == 240, "the club wounds for " + wound(cow) + " ticks instead of 240");
      with(helper, Map.of("bleeding.weaponSeconds", "2"), () -> {
         club.run();
         helper.assertTrue(wound(cow) == 40, "weaponSeconds is ignored");
      });
      with(helper, Map.of("bleeding.weaponSeconds", "0"), () -> {
         club.run();
         helper.assertTrue(wound(cow) == 0, "0 seconds still wounds");
      });
      with(helper, Map.of("bleeding.enabled", "false"), () -> {
         club.run();
         helper.assertTrue(wound(cow) == 0, "bleeds although bleeding is switched off");
      });
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 4);
      with(helper, Map.of("bleeding.playersBleed", "false"), () -> {
         club.run();
         player.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.BLEEDING, 100));
         helper.assertTrue(wound(cow) > 0 && wound(player) == 0, "playersBleed does not tell players from mobs");
      });
      player.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.BLEEDING, 100));
      helper.assertTrue(wound(player) > 0, "players no longer bleed by default");
      player.discard();
      cow.discard();
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void feedingFollowsTheConfig(GameTestHelper helper) throws CommandSyntaxException {
      BullSharkEntity shark = spawn(helper, DwurdySharksModEntities.BULL_SHARK.get());
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 4);
      Runnable feed = () -> {
         player.removeAllEffects();
         player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DwurdySharksModItems.FISH_BUCKET.get()));
         BullSharkRightClickedOnEntityProcedure.execute(shark.level(), 0.0, 0.0, 0.0, shark, player);
      };
      with(helper, Map.of("feeding.enabled", "false"), () -> {
         feed.run();
         helper.assertTrue(player.getMainHandItem().is(DwurdySharksModItems.FISH_BUCKET.get()), "food taken although feeding is off");
      });
      feed.run();
      helper.assertTrue(player.getEffect(DwurdySharksModMobEffects.JAWS).getDuration() == 3000, "the normal bonus changed");
      feed.run();
      helper.assertTrue(!player.hasEffect(DwurdySharksModMobEffects.JAWS), "the cooldown is gone");
      with(helper, Map.of("feeding.cooldownSeconds", "0", "feeding.bonusDurationPercent", "50"), () -> {
         feed.run();
         helper.assertTrue(player.getEffect(DwurdySharksModMobEffects.JAWS).getDuration() == 1500, "bonusDurationPercent is ignored");
      });
      with(helper, Map.of("feeding.cooldownSeconds", "0", "feeding.bonusDurationPercent", "0"), () -> {
         feed.run();
         helper.assertTrue(player.getMainHandItem().is(Items.BUCKET) && !player.hasEffect(DwurdySharksModMobEffects.JAWS), "0 percent still gives the effect");
      });
      player.discard();
      shark.discard();
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void lootTablesGiveWhatWasFixedBefore(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      collect(helper);
      Map<EntityType<? extends LivingEntity>, Item> fed = Map.of(
         DwurdySharksModEntities.BLUE_SHARK.get(), Items.TURTLE_SCUTE,
         DwurdySharksModEntities.GREENLAND_SHARK.get(), Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE,
         DwurdySharksModEntities.LEMON_SHARK.get(), DwurdySharksModItems.SUCKER.get(),
         DwurdySharksModEntities.TIGER_SHARK.get(), DwurdySharksModItems.SHARK_TOOTH.get());
      fed.forEach((type, item) -> {
         SharkLootProcedure.dropFeedingReward(level, create(helper, type));
         assertFound(helper, "feeding " + type, Map.of(item, 1));
      });
      SharkLootProcedure.dropFeedingReward(level, create(helper, DwurdySharksModEntities.BULL_SHARK.get()));
      assertFound(helper, "feeding a bull shark", Map.of());

      Map<EntityType<?>, Item> trophies = new LinkedHashMap<>();
      trophies.put(EntityType.TURTLE, Items.TURTLE_SCUTE);
      trophies.put(EntityType.VILLAGER, Items.EMERALD);
      for (EntityType<?> zombie : List.of(EntityType.ZOMBIE, EntityType.HUSK, EntityType.DROWNED, EntityType.ZOMBIE_VILLAGER, EntityType.ZOMBIFIED_PIGLIN)) {
         trophies.put(zombie, Items.ZOMBIE_HEAD);
      }
      trophies.put(EntityType.CREEPER, Items.CREEPER_HEAD);
      trophies.put(EntityType.PIGLIN, Items.PIGLIN_HEAD);
      trophies.put(EntityType.PIGLIN_BRUTE, Items.PIGLIN_HEAD);
      trophies.put(EntityType.SKELETON, Items.SKELETON_SKULL);
      trophies.put(EntityType.STRAY, null);
      trophies.put(EntityType.COW, null);
      trophies.forEach((victim, item) -> {
         kill(helper, DwurdySharksModEntities.WHITETIP_SHARK.get(), victim);
         assertFound(helper, "whitetip kills " + victim, item == null ? Map.of() : Map.of(item, 1));
      });
      kill(helper, DwurdySharksModEntities.MAKO_SHARK.get(), EntityType.COD);
      assertFound(helper, "mako kill", Map.of(Items.BONE_MEAL, 1));
      kill(helper, DwurdySharksModEntities.MEGALODON.get(), DwurdySharksModEntities.GREATER_AXODILE.get());
      assertFound(helper, "megalodon kills a greater axodile", Map.of(DwurdySharksModItems.MEGALODON_TOOTH.get(), 1));
      kill(helper, DwurdySharksModEntities.MEGALODON.get(), EntityType.COD);
      assertFound(helper, "megalodon kills a cod", Map.of());

      Map<EntityType<? extends LivingEntity>, Item> fish = Map.of(
         DwurdySharksModEntities.KRILL.get(), DwurdySharksModItems.KRILL_ITEM.get(),
         DwurdySharksModEntities.BARRACUDA.get(), DwurdySharksModItems.RAW_BARRACUDA.get(),
         DwurdySharksModEntities.PILOT_FISH.get(), DwurdySharksModItems.RAW_PILOT_FISH.get(),
         DwurdySharksModEntities.REMORA.get(), DwurdySharksModItems.SUCKER.get());
      fish.forEach((type, item) -> {
         LivingEntity animal = spawn(helper, type);
         animal.kill(level);
         Map<Item, Integer> found = collect(helper);
         found.remove(Items.BONE_MEAL);
         helper.assertTrue(found.equals(Map.of(item, 1)), type + " dropped " + found);
      });
      helper.succeed();
   }

   private static void kill(GameTestHelper helper, EntityType<? extends LivingEntity> shark, EntityType<?> victim) {
      LivingEntity killer = create(helper, shark);
      SharkLootProcedure.dropKillTrophy(killer, create(helper, victim), helper.getLevel().damageSources().mobAttack(killer));
   }

   private static void assertFound(GameTestHelper helper, String what, Map<Item, Integer> expected) {
      Map<Item, Integer> found = collect(helper);
      helper.assertTrue(found.equals(expected), what + ": " + found + " instead of " + expected);
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void tamingFollowsTheConfig(GameTestHelper helper) throws CommandSyntaxException {
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 4);
      for (var type : List.of(DwurdySharksModEntities.NURSE_SHARK.get(), DwurdySharksModEntities.LAND_SHARK.get())) {
         var shark = (net.minecraft.world.entity.TamableAnimal)spawn(helper, type);
         player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COD, 5));
         with(helper, Map.of("taming.enabled", "false"), () -> {
            for (int i = 0; i < 30; i++) {
               shark.mobInteract(player, InteractionHand.MAIN_HAND);
            }
            helper.assertTrue(!shark.isTame() && player.getMainHandItem().getCount() == 5 && !shark.isInLove(), type + " took the food although taming is off");
         });
         with(helper, Map.of("taming.chanceOneIn", "1"), () -> {
            shark.mobInteract(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(shark.isTame() && player.getMainHandItem().getCount() == 4, type + " was not tamed by the first feeding");
         });
         shark.discard();
      }
      player.discard();
      helper.succeed();
   }

   @SharkTest(batch = "aggressive_species", timeoutTicks = 100)
   public static void oneSpeciesCanBeExemptFromHuntingPlayers(GameTestHelper helper) throws CommandSyntaxException {
      BullSharkEntity bull = create(helper, DwurdySharksModEntities.BULL_SHARK.get());
      Entity megalodon = create(helper, DwurdySharksModEntities.MEGALODON.get());
      var rules = helper.getLevel().getGameRules();
      var aggressive = DwurdySharksModGameRules.AGGRESSIVE_SHARKS.get();
      boolean before = rules.get(aggressive);
      try {
         rules.set(aggressive, false, helper.getLevel().getServer());
         helper.assertTrue(!AggressiveSharksProcedureProcedure.execute(bull), "hunts players with the game rule off");
         rules.set(aggressive, true, helper.getLevel().getServer());
         helper.assertTrue(AggressiveSharksProcedureProcedure.execute(bull), "does not hunt players with the game rule on");
         with(helper, Map.of("behavior.huntsPlayers.bull_shark", "false"), () -> helper.assertTrue(
            !AggressiveSharksProcedureProcedure.execute(bull) && AggressiveSharksProcedureProcedure.execute(megalodon),
            "the exemption covers the wrong species"));
      } finally {
         rules.set(aggressive, before, helper.getLevel().getServer());
      }
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void healthOverrideFillsAndSurvivesSaving(GameTestHelper helper) throws CommandSyntaxException {
      BullSharkEntity loaded = spawn(helper, DwurdySharksModEntities.BULL_SHARK.get());
      float normal = loaded.getMaxHealth();
      with(helper, Map.of("damage.speciesHealth.bull_shark", String.valueOf(normal * 4.0F)), () -> {
         ConfigAttributeProcedure.applyToLoaded(helper.getLevel().getServer());
         helper.assertTrue(loaded.getMaxHealth() == normal * 4.0F && loaded.getHealth() == normal * 4.0F,
            "a loaded shark has " + loaded.getHealth() + " of " + loaded.getMaxHealth());
         BullSharkEntity fresh = spawn(helper, DwurdySharksModEntities.BULL_SHARK.get());
         helper.assertTrue(fresh.getHealth() == normal * 4.0F, "a new shark starts with " + fresh.getHealth() + " of " + fresh.getMaxHealth());
         fresh.setHealth(normal * 3.0F);
         TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
         fresh.saveWithoutId(output);
         CompoundTag saved = output.buildResult();
         fresh.discard();
         BullSharkEntity reloaded = create(helper, DwurdySharksModEntities.BULL_SHARK.get());
         reloaded.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
         helper.getLevel().addFreshEntity(reloaded);
         helper.assertTrue(reloaded.getHealth() == normal * 3.0F, "after loading the shark has " + reloaded.getHealth() + " instead of " + normal * 3.0F);
         reloaded.discard();
      });
      ConfigAttributeProcedure.applyToLoaded(helper.getLevel().getServer());
      helper.assertTrue(loaded.getMaxHealth() == normal && loaded.getHealth() == normal, "the override stayed after a reset");
      loaded.discard();
      helper.succeed();
   }

   private static List<MerchantOffer> plushOffers(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      NurseSharkEntity anyone = create(helper, DwurdySharksModEntities.NURSE_SHARK.get());
      LootContext context = new LootContext.Builder(new LootParams.Builder(level)
         .withParameter(LootContextParams.ORIGIN, anyone.position())
         .withParameter(LootContextParams.THIS_ENTITY, anyone)
         .withParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE)
         .create(LootContextParamSets.VILLAGER_TRADE)).create(Optional.empty());
      List<MerchantOffer> offers = new ArrayList<>();
      TagKey<VillagerTrade> expert = TagKey.create(Registries.VILLAGER_TRADE, Identifier.withDefaultNamespace("shepherd/level_4"));
      level.registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE).getOrThrow(expert).forEach(trade -> {
         MerchantOffer offer = trade.value().getOffer(context);
         if (offer != null && offer.getResult().is(DwurdySharksModBlocks.SHARK_PLUSH_BLOCK.get().asItem())) {
            offers.add(offer);
         }
      });
      return offers;
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void plushTradeFollowsTheConfig(GameTestHelper helper) throws CommandSyntaxException {
      List<MerchantOffer> offers = plushOffers(helper);
      helper.assertTrue(offers.size() == 1, offers.size() + " plushie offers");
      MerchantOffer normal = offers.get(0);
      helper.assertTrue(normal.getCostA().is(Items.EMERALD) && normal.getCostA().getCount() == 29 && normal.getMaxUses() == 10 && normal.getXp() == 10,
         "the normal offer changed");
      with(helper, Map.of("sharkPlushTrade.emeralds", "5"), () ->
         helper.assertTrue(plushOffers(helper).get(0).getCostA().getCount() == 5, "the price is ignored"));
      with(helper, Map.of("sharkPlushTrade.enabled", "false"), () -> helper.assertTrue(plushOffers(helper).isEmpty(), "still offered"));
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void everySpeciesInTheConfigExists(GameTestHelper helper) {
      for (ConfigKeys.Key key : ConfigKeys.all()) {
         if (key.path().startsWith("behavior.huntsPlayers.") || key.path().startsWith("damage.speciesHealth.")) {
            Identifier id = Identifier.fromNamespaceAndPath("dwurdysharks", key.path().substring(key.path().lastIndexOf('.') + 1));
            helper.assertTrue(BuiltInRegistries.ENTITY_TYPE.containsKey(id), key.path() + " names no entity");
         }
      }
      helper.succeed();
   }
}
