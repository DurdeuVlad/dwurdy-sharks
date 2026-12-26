package net.mcreator.sharks.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DSL;
import com.mojang.serialization.Dynamic;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import net.mcreator.sharks.DwurdySharksMod;
import net.mcreator.sharks.compat.WorldUpgradeIds;
import net.mcreator.sharks.entity.AxodileEntity;
import net.mcreator.sharks.entity.BonnetheadSharkEntity;
import net.mcreator.sharks.entity.MakoSharkEntity;
import net.mcreator.sharks.entity.SeekingArrowEntity;
import net.mcreator.sharks.entity.TigerSharkEntity;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModBlocks;
import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.mcreator.sharks.item.SharkBucketItem;
import net.mcreator.sharks.procedures.AxodileOnEntityTickUpdateProcedure;
import net.mcreator.sharks.procedures.BleedingOnEffectActiveTickProcedure;
import net.mcreator.sharks.procedures.HomingProjectileProcedure;
import net.mcreator.sharks.procedures.LandMineProcedure;
import net.mcreator.sharks.procedures.LegacyFrenzyRepairProcedure;
import net.mcreator.sharks.procedures.TigerSharkRightClickedOnEntityProcedure;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Regression tests for the 1.5.0 stability release: each one failed, or could not pass, on 1.4.1. */
public class StabilityGameTests {
   private static ItemStack fishBucket() {
      return new ItemStack(DwurdySharksModItems.FISH_BUCKET.get());
   }

   private static void feed(TigerSharkEntity shark, ServerPlayer player) {
      TigerSharkRightClickedOnEntityProcedure.execute(shark.level(), shark.getX(), shark.getY(), shark.getZ(), shark, player);
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void frenzyLeavesBaseAttributesAlone(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      MakoSharkEntity shark = helper.spawnWithNoFreeWill(DwurdySharksModEntities.MAKO_SHARK.get(), 3, 2, 3);
      double swimBase = shark.getAttributeBaseValue(NeoForgeMod.SWIM_SPEED);
      double knockbackBase = shark.getAttributeBaseValue(Attributes.KNOCKBACK_RESISTANCE);
      for (int i = 0; i < 20; i++) {
         shark.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY, 60 + i, 2, true, false));
      }
      helper.assertTrue(shark.getAttributeValue(NeoForgeMod.SWIM_SPEED) > swimBase, "Frenzy did not raise swim speed");
      helper.assertTrue(shark.getAttributeValue(NeoForgeMod.SWIM_SPEED) < swimBase + 5.0, "Frenzy stacked on itself");
      helper.assertTrue(shark.getAttributeBaseValue(NeoForgeMod.SWIM_SPEED) == swimBase, "Frenzy changed the saved swim speed");
      shark.removeEffect(DwurdySharksModMobEffects.FRENZY);
      helper.assertTrue(shark.getAttributeValue(NeoForgeMod.SWIM_SPEED) == swimBase, "swim speed did not return to normal");
      helper.assertTrue(shark.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) == knockbackBase, "knockback resistance did not return to normal");
      helper.succeed();
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void damagedFrenzyAttributesAreRepairedOnce(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      MakoSharkEntity shark = helper.spawnWithNoFreeWill(DwurdySharksModEntities.MAKO_SHARK.get(), 3, 2, 3);
      double normal = shark.getAttributeBaseValue(NeoForgeMod.SWIM_SPEED);
      shark.getAttribute(NeoForgeMod.SWIM_SPEED).setBaseValue(845.0);
      LegacyFrenzyRepairProcedure.repairMob(shark);
      helper.assertTrue(shark.getAttributeBaseValue(NeoForgeMod.SWIM_SPEED) == normal, "corrupted swim speed was not repaired");
      shark.getAttribute(NeoForgeMod.SWIM_SPEED).setBaseValue(2.0);
      LegacyFrenzyRepairProcedure.repairMob(shark);
      helper.assertTrue(shark.getAttributeBaseValue(NeoForgeMod.SWIM_SPEED) == 2.0, "repair ran twice and undid another mod's change");
      helper.succeed();
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void feedingRewardsOncePerCooldown(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      TigerSharkEntity shark = helper.spawnWithNoFreeWill(DwurdySharksModEntities.TIGER_SHARK.get(), 3, 2, 3);
      // What a 1.4.1 world holds when the server stopped during the cooldown: the shark could never be fed again.
      shark.getPersistentData().putBoolean("canBeMilked", true);
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 4);
      player.setItemInHand(InteractionHand.MAIN_HAND, fishBucket());
      feed(shark, player);
      helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "feeding did not leave an empty bucket");
      helper.assertTrue(countItems(helper, shark, DwurdySharksModItems.SHARK_TOOTH.get()) == 1, "tiger shark did not drop one tooth");
      player.setItemInHand(InteractionHand.MAIN_HAND, fishBucket());
      feed(shark, player);
      helper.assertTrue(player.getMainHandItem().is(DwurdySharksModItems.FISH_BUCKET.get()), "food was taken during the cooldown");
      helper.assertTrue(countItems(helper, shark, DwurdySharksModItems.SHARK_TOOTH.get()) == 1, "tiger shark paid twice");
      helper.succeed();
   }

   private static int countItems(GameTestHelper helper, net.minecraft.world.entity.Entity around, net.minecraft.world.item.Item item) {
      return helper.getLevel().getEntitiesOfClass(ItemEntity.class, around.getBoundingBox().inflate(4.0), e -> e.getItem().is(item))
         .stream().mapToInt(e -> e.getItem().getCount()).sum();
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void dyingSharkDoesNotEatItselfBackToLife(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      TigerSharkEntity shark = helper.spawnWithNoFreeWill(DwurdySharksModEntities.TIGER_SHARK.get(), 3, 2, 3);
      shark.kill(helper.getLevel());
      helper.assertTrue(shark.isDeadOrDying(), "the shark survived /kill");
      helper.getLevel().addFreshEntity(new ItemEntity(helper.getLevel(), shark.getX(), shark.getY(), shark.getZ(), new ItemStack(Items.COD, 3)));
      helper.runAfterDelay(15L, () -> helper.assertTrue(shark.isDeadOrDying(), "a dead shark ate food and got health back"));
      helper.runAfterDelay(40L, () -> {
         helper.assertTrue(shark.isRemoved(), "a dead shark is still in the world");
         helper.succeed();
      });
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void bucketKeepsNameAndHealth(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      BonnetheadSharkEntity shark = helper.spawnWithNoFreeWill(DwurdySharksModEntities.BONNETHEAD_SHARK.get(), 3, 2, 3);
      ServerPlayer owner = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 3, 4);
      shark.setCustomName(Component.literal("Shovel"));
      shark.setHealth(2.0F);
      owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
      helper.assertTrue(SharkBucketItem.pickUp(shark, owner, DwurdySharksModItems.BONNETHEAD_SHARK_BUCKET.get()), "the shark could not be bucketed");
      helper.assertTrue(shark.isRemoved(), "shark is still in the world after being bucketed");

      BonnetheadSharkEntity released = pourOut(helper, owner);
      helper.assertTrue(owner.getMainHandItem().is(Items.BUCKET), "releasing did not leave an empty bucket");
      helper.assertTrue(released.getCustomName() != null && "Shovel".equals(released.getCustomName().getString()), "name was lost");
      helper.assertTrue(released.getHealth() == 2.0F, "health was lost: " + released.getHealth());
      helper.assertTrue(released.isPersistenceRequired(), "released shark could despawn");
      helper.succeed();
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void bucketsFilledByOlderVersionsStillWork(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 3, 4);
      ItemStack bucket = new ItemStack(DwurdySharksModItems.BONNETHEAD_SHARK_BUCKET.get());
      CompoundTag data = new CompoundTag();
      data.putDouble("health", 3.0);
      bucket.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
      bucket.set(DataComponents.CUSTOM_NAME, Component.literal(DwurdySharksModEntities.BONNETHEAD_SHARK.get().getDescription().getString()));
      player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
      BonnetheadSharkEntity released = pourOut(helper, player);
      helper.assertTrue(released.getHealth() == 3.0F, "health in an old bucket was ignored");
      helper.assertTrue(released.getCustomName() == null, "the species name was applied as a name tag");
      helper.succeed();
   }

   private static BonnetheadSharkEntity pourOut(GameTestHelper helper, ServerPlayer player) {
      ServerLevel level = helper.getLevel();
      player.setXRot(90.0F);
      if (player.getMainHandItem().use(level, player, InteractionHand.MAIN_HAND) instanceof InteractionResult.Success success
         && success.heldItemTransformedTo() != null) {
         player.setItemInHand(InteractionHand.MAIN_HAND, success.heldItemTransformedTo());
      }
      List<BonnetheadSharkEntity> found = level.getEntitiesOfClass(BonnetheadSharkEntity.class, player.getBoundingBox().inflate(8.0));
      helper.assertTrue(found.size() == 1, "expected one released shark, found " + found.size());
      return found.getFirst();
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void worldUpgradeKnowsEveryMobAndContainer(GameTestHelper helper) {
      helper.assertValueEqual(Set.copyOf(WorldUpgradeIds.ENTITIES), modIds(BuiltInRegistries.ENTITY_TYPE), "entities known to the world upgrade");
      helper.assertValueEqual(Set.copyOf(WorldUpgradeIds.BLOCK_ENTITIES), modIds(BuiltInRegistries.BLOCK_ENTITY_TYPE), "containers known to the world upgrade");
      helper.succeed();
   }

   private static Set<String> modIds(Registry<?> registry) {
      return registry.keySet().stream().filter(id -> id.getNamespace().equals(DwurdySharksMod.MODID)).map(Identifier::toString).collect(Collectors.toSet());
   }

   /** A shark in a chunk used to stop the upgrade of everything else in it. Chunk as Minecraft 1.21.1 saved it. */
   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void entitiesOfOlderWorldsKeepNamesAndGear(GameTestHelper helper) throws CommandSyntaxException {
      CompoundTag chunk = TagParser.parseCompoundFully("""
         {DataVersion:3955,Position:[I;0,0],Entities:[
         {id:"dwurdysharks:thalassoger",CustomName:'"Captain"',HandItems:[{id:"dwurdysharks:maelstrom",count:1},{}],
         attributes:[{id:"minecraft:generic.max_health",base:55.0d}]},
         {id:"minecraft:zombie",CustomName:'{"text":"Zed"}',ArmorItems:[{},{},{id:"dwurdysharks:jagged_chestplate",count:1},{}]}]}""");
      CompoundTag upgraded = DataFixTypes.ENTITY_CHUNK.updateToCurrentVersion(DataFixers.getDataFixer(), chunk, 3955);
      CompoundTag captain = upgraded.getListOrEmpty("Entities").getCompoundOrEmpty(0);
      CompoundTag zombie = upgraded.getListOrEmpty("Entities").getCompoundOrEmpty(1);
      helper.assertValueEqual(captain.getStringOr("CustomName", ""), "Captain", "name of the thalassoger");
      helper.assertValueEqual(
         captain.getCompoundOrEmpty("equipment").getCompoundOrEmpty("mainhand").getStringOr("id", ""), "dwurdysharks:maelstrom", "item in its hand"
      );
      helper.assertValueEqual(
         captain.getListOrEmpty("attributes").getCompoundOrEmpty(0).getStringOr("id", ""), "minecraft:max_health", "attribute"
      );
      helper.assertValueEqual(
         zombie.getCompoundOrEmpty("equipment").getCompoundOrEmpty("chest").getStringOr("id", ""), "dwurdysharks:jagged_chestplate", "armor of a zombie"
      );
      helper.succeed();
   }

   /**
    * Data from before Minecraft 1.13 must still upgrade with our entries in the list. A structure file without a version
    * number counts as such data. Entries in the wrong place make the upgrade throw, or wait forever on Minecraft 1.21.1,
    * so each upgrade gets a thread and a time limit here.
    */
   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void dataFromBeforeTheFlatteningStillUpgrades(GameTestHelper helper) throws CommandSyntaxException {
      for (int version : new int[]{500, 1343, 1459, 1465, 1469, 1905}) {
         boolean named = version > 704;
         boolean flat = version > 1451;
         String chestNbt = "{id:\"%s\",Items:[{id:\"minecraft:%s,Count:3b,Slot:0b}]}"
            .formatted(named ? "minecraft:chest" : "Chest", flat ? "granite\"" : "stone\",Damage:1s");
         String zombieNbt = "{id:\"%s\",CustomName:%s,HandItems:[{id:\"minecraft:stick\",Count:1b},{}]}"
            .formatted(named ? "minecraft:zombie" : "Zombie", version > 1457 ? "'{\"text\":\"Zed\"}'" : "\"Zed\"");
         CompoundTag structure = TagParser.parseCompoundFully("""
            {size:[1,1,1],palette:[{Name:"minecraft:chest"}],blocks:[{state:0,pos:[0,0,0],nbt:%s}],
            entities:[{pos:[0.5d,0.0d,0.5d],blockPos:[0,0,0],nbt:%s}]}""".formatted(chestNbt, zombieNbt));
         CompoundTag upgraded = upgrade(helper, References.STRUCTURE, structure, version);
         assertUpgraded(helper, version, "structure", upgraded.getListOrEmpty("blocks").getCompoundOrEmpty(0).getCompoundOrEmpty("nbt"),
            upgraded.getListOrEmpty("entities").getCompoundOrEmpty(0).getCompoundOrEmpty("nbt"));
         assertUpgraded(helper, version, "single", upgrade(helper, References.BLOCK_ENTITY, TagParser.parseCompoundFully(chestNbt), version),
            upgrade(helper, References.ENTITY, TagParser.parseCompoundFully(zombieNbt), version));
         for (String item : List.of("spawn_egg\",Count:1b,tag:{EntityTag:" + zombieNbt,
            "spawn_egg\",Count:1b,tag:{EntityTag:{id:\"" + (named ? "minecraft:horse" : "EntityHorse") + "\",ArmorItem:{id:\"minecraft:stick\",Count:1b}}", "chest\",Count:1b,tag:{BlockEntityTag:" + chestNbt)) {
            CompoundTag stack = upgrade(helper, References.ITEM_STACK, TagParser.parseCompoundFully("{id:\"minecraft:" + item + "}}"), version);
            helper.assertTrue(stack.contains("components"), "stored data lost (item from version " + version + "): " + stack);
         }
      }
      helper.succeed();
   }

   private static CompoundTag upgrade(GameTestHelper helper, DSL.TypeReference type, CompoundTag old, int version) {
      int current = SharedConstants.getCurrentVersion().dataVersion().version();
      CompletableFuture<CompoundTag> result = new CompletableFuture<>();
      Thread.ofPlatform().daemon().start(() -> {
         try {
            result.complete((CompoundTag)DataFixers.getDataFixer().update(type, new Dynamic<>(NbtOps.INSTANCE, old), version, current).getValue());
         } catch (Throwable t) {
            result.completeExceptionally(t);
         }
      });
      try {
         return result.get(30, TimeUnit.SECONDS);
      } catch (Exception e) {
         throw helper.assertionException("upgrade of " + type.typeName() + " from version " + version + " failed: " + e);
      }
   }

   private static void assertUpgraded(GameTestHelper helper, int version, String what, CompoundTag chest, CompoundTag zombie) {
      String where = " (" + what + " from version " + version + ")";
      CompoundTag stone = chest.getListOrEmpty("Items").getCompoundOrEmpty(0);
      helper.assertValueEqual(stone.getStringOr("id", ""), "minecraft:granite", "item in the chest" + where);
      helper.assertValueEqual(stone.getIntOr("count", 0), 3, "item count" + where);
      helper.assertValueEqual(zombie.getStringOr("id", ""), "minecraft:zombie", "mob" + where);
      helper.assertTrue(String.valueOf(zombie.get("CustomName")).contains("Zed"), "mob name lost" + where + ": " + zombie);
      helper.assertValueEqual(
         zombie.getCompoundOrEmpty("equipment").getCompoundOrEmpty("mainhand").getStringOr("id", ""), "minecraft:stick", "item in its hand" + where
      );
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void illagerChestsKeepVanillaLoot(GameTestHelper helper) {
      for (ResourceKey<LootTable> table : List.of(BuiltInLootTables.PILLAGER_OUTPOST, BuiltInLootTables.WOODLAND_MANSION)) {
         List<ItemStack> loot = new ArrayList<>();
         LootParams params = new LootParams.Builder(helper.getLevel())
            .withParameter(LootContextParams.ORIGIN, helper.absoluteVec(Vec3.ZERO)).create(LootContextParamSets.CHEST);
         for (int seed = 1; seed <= 200; seed++) {
            loot.addAll(helper.getLevel().getServer().reloadableRegistries().getLootTable(table).getRandomItems(params, seed));
         }
         helper.assertTrue(loot.stream().anyMatch(s -> s.is(Items.WHEAT)), table.identifier() + " lost its vanilla loot");
         helper.assertTrue(loot.stream().anyMatch(s -> s.is(DwurdySharksModItems.MUTATED_EGG.get())), table.identifier() + " has no mutated egg");
         helper.assertTrue(loot.stream().anyMatch(s -> s.is(DwurdySharksModItems.SHARK_FIN.get())), table.identifier() + " has no shark fin");
      }
      helper.succeed();
   }

   @SharkTest(batch = "stability_mine", timeoutTicks = 100)
   public static void primedLandMineGoesOffWithoutTheWorkQueue(GameTestHelper helper) {
      BlockPos pos = new BlockPos(3, 3, 3);
      helper.setBlock(pos.below(), Blocks.OBSIDIAN);
      helper.setBlock(pos, DwurdySharksModBlocks.LAND_MINE.get());
      ItemStack drop = Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null).stream()
         .findFirst().orElse(ItemStack.EMPTY);
      helper.assertTrue(drop.is(DwurdySharksModItems.LAND_MINE.get()), "a mined land mine drops nothing");
      int queued = DwurdySharksMod.getPendingServerWork();
      LandMineProcedure.trigger(helper.getLevel(), helper.absolutePos(pos));
      helper.assertBlockPresent(DwurdySharksModBlocks.LAND_MINE_PRIMED.get(), pos);
      helper.assertTrue(DwurdySharksMod.getPendingServerWork() == queued, "the fuse still depends on unsaved queued work");
      helper.runAfterDelay(DwurdySharksConfig.LAND_MINE_FUSE_TICKS.get() + 3L, () -> {
         helper.assertBlockNotPresent(DwurdySharksModBlocks.LAND_MINE_PRIMED.get(), pos);
         helper.succeed();
      });
   }

   @SharkTest(batch = "stability_mine", timeoutTicks = 100)
   public static void landMineFallsOffWhenItsFloorIsRemoved(GameTestHelper helper) {
      BlockPos pos = new BlockPos(3, 3, 3);
      helper.setBlock(pos.below(), Blocks.OBSIDIAN);
      helper.setBlock(pos, DwurdySharksModBlocks.LAND_MINE.get());
      helper.setBlock(pos.below(), Blocks.AIR);
      helper.runAfterDelay(5L, () -> {
         helper.assertBlockNotPresent(DwurdySharksModBlocks.LAND_MINE.get(), pos);
         helper.assertItemEntityPresent(DwurdySharksModItems.LAND_MINE.get(), pos, 4.0);
         helper.succeed();
      });
   }

   @SharkTest(batch = "config", timeoutTicks = 200)
   public static void gameplaySpawnsIgnoreTheNaturalSpawnSwitch(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      BlockPos pos = helper.absolutePos(new BlockPos(3, 2, 3));
      boolean previous = DwurdySharksConfig.SPAWNING_ENABLED.get();
      DwurdySharksConfig.SPAWNING_ENABLED.set(false);
      try {
         helper.assertTrue(DwurdySharksModEntities.COOKIECUTTER_SHARK.get().spawn(level, pos, EntitySpawnReason.NATURAL) == null,
            "natural spawn was not cancelled");
         helper.assertTrue(DwurdySharksModEntities.COOKIECUTTER_SHARK.get().spawn(level, pos, EntitySpawnReason.MOB_SUMMONED) != null,
            "a parasite vanished instead of emerging");
         helper.assertTrue(DwurdySharksModEntities.BONNETHEAD_SHARK.get().spawn(level, pos, EntitySpawnReason.BUCKET) != null,
            "a bucketed shark vanished");
      } finally {
         DwurdySharksConfig.SPAWNING_ENABLED.set(previous);
      }
      helper.succeed();
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void seekingArrowSparesOwnerAndPets(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      ServerPlayer owner = DwurdySharksGameTests.placeSurvivalPlayer(helper, 1, 2, 1);
      Wolf pet = helper.spawnWithNoFreeWill(EntityType.WOLF, 2, 2, 3);
      pet.tame(owner);
      SeekingArrowEntity arrow = new SeekingArrowEntity(DwurdySharksModEntities.SEEKING_ARROW.get(), level);
      arrow.setOwner(owner);
      arrow.setPos(pet.position().add(0.0, 1.0, 0.5));
      Vec3 heading = new Vec3(0.0, 0.0, -0.5);
      arrow.setDeltaMovement(heading);
      HomingProjectileProcedure.execute(arrow, candidate -> candidate == pet || candidate == owner);
      helper.assertTrue(arrow.getDeltaMovement().equals(heading), "arrow turned towards its owner or their pet");

      Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 5, 2, 3);
      arrow.setPos(zombie.getBoundingBox().getCenter());
      HomingProjectileProcedure.execute(arrow, candidate -> candidate == zombie);
      helper.assertTrue(Double.isFinite(arrow.getDeltaMovement().lengthSqr()), "arrow motion became NaN inside its target");
      arrow.setPos(zombie.getBoundingBox().getCenter().add(0.0, 0.0, 4.0));
      HomingProjectileProcedure.execute(arrow, candidate -> candidate == zombie);
      helper.assertTrue(arrow.getDeltaMovement().z < -0.9, "arrow did not home in on a zombie");
      helper.succeed();
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void maelstromBowCostsOneArrowAndOneDurability(GameTestHelper helper) {
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 3);
      ItemStack bow = new ItemStack(DwurdySharksModItems.MAELSTROM_BOW.get());
      player.setItemInHand(InteractionHand.MAIN_HAND, bow);
      player.getInventory().setItem(9, new ItemStack(Items.ARROW, 5));
      bow.releaseUsing(helper.getLevel(), player, bow.getUseDuration(player) - 30);
      helper.assertTrue(player.getInventory().getItem(9).getCount() == 4, "bow used " + (5 - player.getInventory().getItem(9).getCount()) + " arrows");
      helper.assertTrue(bow.getDamageValue() == 1, "bow lost " + bow.getDamageValue() + " durability");
      helper.succeed();
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void bleedingRespectsTotems(GameTestHelper helper) {
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 3);
      player.setHealth(1.0F);
      player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
      var damage = BleedingOnEffectActiveTickProcedure.bleedingDamage(helper.getLevel());
      helper.assertTrue("death.attack.bleeding".equals("death.attack." + damage.getMsgId()), "bleeding has no death message of its own");
      // Mock players start with spawn protection, so go through a mob as well.
      Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 4, 2, 3);
      zombie.setHealth(1.0F);
      zombie.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
      zombie.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.BLEEDING, 200));
      BleedingOnEffectActiveTickProcedure.execute(zombie);
      helper.assertTrue(zombie.isAlive() && zombie.hasEffect(MobEffects.ABSORPTION), "bleeding ignored a totem of undying");
      helper.succeed();
   }

   @SharkTest(batch = "stability_griefing", timeoutTicks = 100)
   public static void axodileLeavesIceAloneWithoutMobGriefing(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      AxodileEntity axodile = helper.spawnWithNoFreeWill(DwurdySharksModEntities.AXODILE.get(), 3, 2, 3);
      BlockPos ice = BlockPos.containing(axodile.getX(), axodile.getY() + 1.0, axodile.getZ());
      GameRules rules = level.getGameRules();
      boolean previous = rules.get(GameRules.MOB_GRIEFING);
      rules.set(GameRules.MOB_GRIEFING, false, level.getServer());
      level.setBlockAndUpdate(ice, Blocks.PACKED_ICE.defaultBlockState());
      AxodileOnEntityTickUpdateProcedure.execute(level, axodile.getX(), axodile.getY(), axodile.getZ(), axodile);
      boolean kept = level.getBlockState(ice).is(Blocks.PACKED_ICE);
      rules.set(GameRules.MOB_GRIEFING, true, level.getServer());
      AxodileOnEntityTickUpdateProcedure.execute(level, axodile.getX(), axodile.getY(), axodile.getZ(), axodile);
      boolean broken = !level.getBlockState(ice).is(Blocks.PACKED_ICE);
      rules.set(GameRules.MOB_GRIEFING, previous, level.getServer());
      helper.assertTrue(kept, "axodile broke ice with mobGriefing off");
      helper.assertTrue(broken, "axodile no longer breaks ice with mobGriefing on");
      helper.succeed();
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void moddedOceanModifiersSkipVanillaOceans(GameTestHelper helper) {
      var access = helper.getLevel().registryAccess();
      var modifiers = access.lookupOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
      var biomes = access.lookupOrThrow(Registries.BIOME);
      for (String climate : List.of("cold", "temperate", "warm")) {
         var modifier = modifiers.getValue(Identifier.fromNamespaceAndPath("dwurdysharks", "modded_" + climate + "_oceans"));
         helper.assertTrue(modifier instanceof BiomeModifiers.AddSpawnsBiomeModifier, climate + " modded ocean modifier did not load");
         var spawns = (BiomeModifiers.AddSpawnsBiomeModifier)modifier;
         helper.assertTrue(!spawns.spawners().isEmpty(), climate + " modded oceans have no spawns");
         for (var biome : List.of(Biomes.OCEAN, Biomes.DEEP_FROZEN_OCEAN, Biomes.WARM_OCEAN, Biomes.PLAINS)) {
            helper.assertTrue(!spawns.biomes().contains(biomes.getOrThrow(biome)), climate + " modifier doubles spawns in " + biome.identifier());
         }
      }
      helper.succeed();
   }

   @SharkTest(batch = "stability", timeoutTicks = 100)
   public static void bothSharkFinSoupsAreCraftable(GameTestHelper helper) {
      var recipes = helper.getLevel().recipeAccess();
      var context = net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(helper.getLevel());
      for (var soup : List.of(DwurdySharksModItems.SOUP_SHARKFIN.get(), DwurdySharksModItems.SHARK_FIN_SOUP.get())) {
         helper.assertTrue(recipes.getRecipes().stream().anyMatch(r -> r.value().display().stream().anyMatch(d -> d.result().resolveForFirstStack(context).is(soup))), soup + " has no recipe");
      }
      helper.succeed();
   }
}
