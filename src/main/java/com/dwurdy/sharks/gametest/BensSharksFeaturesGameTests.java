package com.dwurdy.sharks.gametest;

import com.dwurdy.sharks.effect.RiptideCharges;
import com.dwurdy.sharks.entity.AngelsharkEntity;
import com.dwurdy.sharks.entity.BullSharkEntity;
import com.dwurdy.sharks.entity.GreaterAxodileEntity;
import com.dwurdy.sharks.entity.LeopardSharkEntity;
import com.dwurdy.sharks.entity.MakoSharkEntity;
import com.dwurdy.sharks.entity.PilotFishEntity;
import com.dwurdy.sharks.entity.SardineEntity;
import com.dwurdy.sharks.entity.SeaLionEntity;
import com.dwurdy.sharks.entity.SeekingArrowEntity;
import com.dwurdy.sharks.entity.SharkMinionEntity;
import com.dwurdy.sharks.entity.ShoalEntity;
import com.dwurdy.sharks.entity.ThalassogerEntity;
import com.dwurdy.sharks.entity.ThresherSharkEntity;
import com.dwurdy.sharks.entity.WhaleSharkEntity;
import com.dwurdy.sharks.entity.behavior.ConfiguredAttributes;
import com.dwurdy.sharks.entity.behavior.Stomach;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import com.dwurdy.sharks.item.SpetumItem;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** The animals, weapons and effects that came with Ben's Sharks 1.2.7 and 1.3.0. */
public class BensSharksFeaturesGameTests {
   private static final String BATCH = "bens_features";
   private static final String CONFIG_BATCH = "bens_features_config";

   private static ItemStack enchanted(GameTestHelper helper, Item item, String enchantment, int level) {
      ItemStack stack = new ItemStack(item);
      stack.enchant(enchantment(helper, enchantment), level);
      return stack;
   }

   private static Holder<Enchantment> enchantment(GameTestHelper helper, String id) {
      return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
         .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, Identifier.parse(id)));
   }

   private static <T extends Entity> List<T> inArena(GameTestHelper helper, Class<T> type) {
      return helper.getLevel().getEntitiesOfClass(type, helper.getBounds().inflate(1.0));
   }

   private static void setDayTime(ServerLevel level, long time) {
      level.clockManager().setTotalTicks(level.registryAccess().getOrThrow(WorldClocks.OVERWORLD), time);
   }

   /** A monster that stands still and does not burn. */
   private static Mob dummy(GameTestHelper helper, double x, double y, double z) {
      Mob mob = helper.spawn(EntityType.HUSK, new Vec3(x, y, z));
      mob.setNoAi(true);
      return mob;
   }

   private static ItemEntity drop(GameTestHelper helper, Item item, int count, double x, double y, double z) {
      Vec3 pos = helper.absoluteVec(new Vec3(x, y, z));
      ItemEntity dropped = new ItemEntity(helper.getLevel(), pos.x, pos.y, pos.z, new ItemStack(item, count), 0.0, 0.0, 0.0);
      helper.getLevel().addFreshEntity(dropped);
      return dropped;
   }

   private static void sandFloor(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      for (int x = 1; x <= 4; x++) {
         for (int z = 1; z <= 4; z++) {
            helper.setBlock(new BlockPos(x, 1, z), Blocks.SAND);
         }
      }
   }

   // ---- animals ----

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void shoalBecomesSardines(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      helper.spawn(DwurdySharksModEntities.SHOAL.get(), 2, 2, 2);
      helper.runAfterDelay(5, () -> {
         helper.assertTrue(inArena(helper, SardineEntity.class).size() == 6, "expected 6 sardines, found " + inArena(helper, SardineEntity.class).size());
         helper.assertTrue(inArena(helper, ShoalEntity.class).isEmpty(), "the shoal itself is still there");
         helper.succeed();
      });
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void thrownEggHatchesMinion(GameTestHelper helper) {
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 2, 2, 2);
      player.setXRot(90.0F);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DwurdySharksModItems.MUTATED_EGG.get()));
      player.gameMode.useItem(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
      helper.assertTrue(player.getMainHandItem().isEmpty(), "the egg is still in the hand");
      helper.succeedWhen(() -> {
         helper.assertTrue(!inArena(helper, SharkMinionEntity.class).isEmpty(), "no shark minion hatched");
         player.discard();
      });
   }

   @SharkTest(batch = BATCH, timeoutTicks = 400)
   public static void minionCollectsFishAndFillsBuckets(GameTestHelper helper) {
      SharkMinionEntity minion = helper.spawn(DwurdySharksModEntities.SHARK_MINION.get(), 2, 2, 2);
      ServerPlayer owner = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 3);
      minion.tame(owner);
      // Its owner stands close enough to pick the fish up first.
      drop(helper, DwurdySharksModItems.RAW_SARDINE.get(), 2, 3.5, 2.0, 2.5).setNeverPickUp();
      helper.startSequence()
         .thenWaitUntil(() -> helper.assertTrue(minion.storedFish() == 2, "stored " + minion.storedFish() + " of 2 fish"))
         .thenExecute(() -> {
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            minion.mobInteract(owner, InteractionHand.MAIN_HAND);
            helper.assertTrue(owner.getMainHandItem().isEmpty(), "it did not take the bucket");
         })
         .thenWaitUntil(() -> helper.assertTrue(inArena(helper, ItemEntity.class).stream().anyMatch(item -> item.getItem().is(DwurdySharksModItems.FISH_BUCKET.get())),
            "it gave no fish bucket back"))
         .thenExecute(() -> {
            helper.assertTrue(minion.storedFish() == 1, "the bucket did not cost a fish");
            owner.discard();
         })
         .thenSucceed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void tamedLeopardSharkFitsInABucket(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      LeopardSharkEntity shark = helper.spawn(DwurdySharksModEntities.LEOPARD_SHARK.get(), 2, 2, 2);
      ServerPlayer owner = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 3);
      shark.tame(owner);
      owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
      shark.mobInteract(owner, InteractionHand.MAIN_HAND);
      helper.assertTrue(owner.getMainHandItem().is(DwurdySharksModItems.LEOPARD_SHARK_BUCKET_TAMED.get()), "the hand holds " + owner.getMainHandItem());
      helper.assertTrue(shark.isRemoved(), "the shark is in the bucket and in the water");
      owner.discard();
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 600)
   public static void hungryAngelsharkHidesInTheSand(GameTestHelper helper) {
      sandFloor(helper);
      AngelsharkEntity shark = helper.spawn(DwurdySharksModEntities.ANGELSHARK.get(), 2, 3, 2);
      helper.succeedWhen(() -> helper.assertTrue(shark.isHidden(), "it does not hide"));
   }

   @SharkTest(batch = BATCH, timeoutTicks = 1200)
   public static void fedAngelsharkDigsSomethingUp(GameTestHelper helper) {
      sandFloor(helper);
      AngelsharkEntity shark = helper.spawn(DwurdySharksModEntities.ANGELSHARK.get(), 2, 3, 2);
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 3, 3);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DwurdySharksModItems.FISH_BUCKET.get()));
      shark.mobInteract(player, InteractionHand.MAIN_HAND);
      helper.assertTrue(shark.isDigging(), "it took no interest in the fish");
      player.discard();
      helper.succeedWhen(() -> helper.assertTrue(!inArena(helper, ItemEntity.class).isEmpty() && !shark.isDigging(), "nothing was dug up"));
   }

   @SharkTest(batch = BATCH, timeoutTicks = 300)
   public static void thresherWhipsWithItsTail(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      ThresherSharkEntity shark = helper.spawn(DwurdySharksModEntities.THRESHER_SHARK.get(), 2, 2, 2);
      Mob victim = dummy(helper, 3.5, 2.0, 3.5);
      shark.setTarget(victim);
      helper.succeedWhen(() -> helper.assertTrue(victim.getHealth() < victim.getMaxHealth(), "the victim is unhurt"));
   }

   @SharkTest(batch = BATCH, timeoutTicks = 400)
   public static void seaLionPlaysWithThrownItemsOnly(GameTestHelper helper) {
      SeaLionEntity seaLion = helper.spawn(DwurdySharksModEntities.SEA_LION.get(), 2, 2, 2);
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 4, 2, 4);
      // Only the game counts here: no hunting, no fleeing and no harm from the animals of the tests next door.
      seaLion.goalSelector.removeAllGoals(goal -> true);
      seaLion.targetSelector.removeAllGoals(goal -> true);
      seaLion.setInvulnerable(true);
      player.setInvulnerable(true);
      ItemEntity lost = drop(helper, Items.DIAMOND, 1, 2.5, 2.0, 3.5);
      ItemEntity ball = drop(helper, Items.SLIME_BALL, 1, 3.5, 2.0, 2.5);
      ball.setPickUpDelay(1000);
      ball.setThrower(player);
      helper.succeedWhen(() -> {
         helper.assertTrue(ball.getPersistentData().getStringOr("dwurdysharks_thrown_by", "").equals(seaLion.getStringUUID()), "it does not play with the ball");
         helper.assertTrue(!lost.getPersistentData().contains("dwurdysharks_thrown_by"), "it played with something nobody threw");
         player.discard();
      });
   }

   @SharkTest(batch = BATCH, timeoutTicks = 200)
   public static void swimmerReachesWhatIsAboveIt(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      PilotFishEntity fish = helper.spawn(DwurdySharksModEntities.PILOT_FISH.get(), 1, 1, 1);
      fish.goalSelector.removeAllGoals(goal -> true);
      fish.targetSelector.removeAllGoals(goal -> true);
      Vec3 above = helper.absoluteVec(new Vec3(4.5, 4.5, 4.5));
      // A hunter looks at its prey all the time, so it starts every stroke with its nose up.
      helper.onEachTick(() -> {
         fish.getLookControl().setLookAt(above);
         fish.getNavigation().moveTo(above.x, above.y, above.z, 1.0);
      });
      helper.succeedWhen(() -> helper.assertTrue(fish.position().subtract(above).horizontalDistance() < 1.0, "it is still at " + helper.relativeVec(fish.position())));
   }

   @SharkTest(batch = BATCH, timeoutTicks = 300)
   public static void seaLionEatsOneFishAtATime(GameTestHelper helper) {
      SeaLionEntity seaLion = helper.spawn(DwurdySharksModEntities.SEA_LION.get(), 2, 2, 2);
      ItemEntity fish = drop(helper, Items.COD, 5, 2.5, 2.0, 2.5);
      helper.succeedWhen(() -> {
         helper.assertTrue(Stomach.content(seaLion) > 0.0, "it ate nothing");
         helper.assertTrue(fish.getItem().getCount() == 4, fish.getItem().getCount() + " of 5 fish are left after the first bite");
      });
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void sardineFlopsOnLand(GameTestHelper helper) {
      SardineEntity sardine = helper.spawn(DwurdySharksModEntities.SARDINE.get(), 2, 2, 2);
      double[] lowest = {Double.MAX_VALUE};
      helper.succeedWhen(() -> {
         lowest[0] = Math.min(lowest[0], sardine.getY());
         helper.assertTrue(sardine.getY() > lowest[0] + 0.3, "it lies still");
      });
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void whaleSharksBreedWithKrill(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      WhaleSharkEntity shark = helper.spawn(DwurdySharksModEntities.WHALE_SHARK.get(), 2, 2, 2);
      helper.assertTrue(shark.isFood(new ItemStack(DwurdySharksModItems.KRILL_ITEM.get())), "krill is no food for it");
      AgeableMob young = shark.getBreedOffspring(helper.getLevel(), shark);
      helper.assertTrue(young instanceof WhaleSharkEntity, "the young is " + young);
      shark.discard();
      helper.succeed();
   }

   // ---- how animals attack ----

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void makoLeapsAtATargetAboveTheWater(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      openRoof(helper);
      MakoSharkEntity mako = helper.spawn(DwurdySharksModEntities.MAKO_SHARK.get(), new Vec3(2.5, 4.0, 2.5));
      Mob victim = dummy(helper, 3.5, 7.0, 3.5);
      victim.setNoGravity(true);
      helper.onEachTick(() -> {
         mako.setTarget(victim);
         if (mako.getDeltaMovement().horizontalDistanceSqr() < 1.0E-3) {
            mako.setDeltaMovement(mako.getDeltaMovement().add(0.05, 0.0, 0.05));
         }
      });
      helper.succeedWhen(() -> helper.assertTrue(mako.getY() > helper.absoluteVec(new Vec3(0.0, 6.0, 0.0)).y, "it stays in the water"));
   }

   @SharkTest(batch = BATCH, timeoutTicks = 400)
   public static void greaterAxodileRollsAndIsDazed(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      GreaterAxodileEntity axodile = helper.spawn(DwurdySharksModEntities.GREATER_AXODILE.get(), new Vec3(0.5, 7.0, 0.5));
      Mob victim = dummy(helper, 5.5, 7.0, 5.5);
      // Else it now and then rolls after an animal of the test next door and falls off the roof.
      axodile.targetSelector.removeAllGoals(goal -> true);
      boolean[] rolled = {false};
      helper.onEachTick(() -> {
         rolled[0] |= axodile.isRolling();
         if (!axodile.isDazed()) {
            axodile.setTarget(victim);
         }
      });
      helper.succeedWhen(() -> {
         helper.assertTrue(rolled[0], "it does not roll");
         helper.assertTrue(axodile.isDazed(), "it is not dazed");
         helper.assertTrue(victim.getHealth() < victim.getMaxHealth(), "the victim is unhurt");
      });
   }

   /** Minecraft puts a lid of barriers on every test. */
   @SharkTest(batch = CONFIG_BATCH, timeoutTicks = 300)
   public static void fullSharkEatsNothingMoreAndSparesAnimals(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      BullSharkEntity shark = helper.spawn(DwurdySharksModEntities.BULL_SHARK.get(), 2, 3, 2);
      shark.setNoAi(true);
      Mob cow = helper.spawn(EntityType.COW, 1, 3, 1);
      Mob husk = helper.spawn(EntityType.HUSK, 1, 3, 2);
      helper.assertTrue(!Stomach.spares(shark, cow), "a hungry shark spares a cow");
      Stomach.eat(shark, 19.0);
      helper.assertTrue(!Stomach.isFull(shark), "full with 19 of 20");
      Stomach.eat(shark, 5.0);
      helper.assertTrue(Stomach.content(shark) == 20.0, "it holds " + Stomach.content(shark));
      helper.assertTrue(Stomach.spares(shark, cow) && Stomach.spares(shark, husk), "a full shark hunts for food");
      shark.setLastHurtByMob(cow);
      helper.assertTrue(!Stomach.spares(shark, cow), "a full shark does not fight back");
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 3);
      helper.assertTrue(!Stomach.spares(shark, player), "a full shark spares players");
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DwurdySharksModItems.FISH_BUCKET.get()));
      shark.mobInteract(player, InteractionHand.MAIN_HAND);
      helper.assertTrue(player.getMainHandItem().is(DwurdySharksModItems.FISH_BUCKET.get()), "a full shark took the bucket");
      drop(helper, Items.APPLE, 1, 2.5, 3.0, 2.5).setNeverPickUp();
      helper.runAfterDelay(40, () -> {
         boolean left = inArena(helper, ItemEntity.class).stream().anyMatch(item -> item.getItem().is(Items.APPLE));
         DwurdySharksConfig.STOMACH_ENABLED.set(false);
         boolean spares = Stomach.spares(shark, husk);
         DwurdySharksConfig.STOMACH_ENABLED.set(true);
         player.discard();
         helper.assertTrue(left, "a full shark ate the apple");
         helper.assertTrue(!spares, "switched off it still spares a husk");
         helper.succeed();
      });
   }

   @SharkTest(batch = CONFIG_BATCH, timeoutTicks = 400)
   public static void sharksHealFromTheirStomachAndDigest(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      BullSharkEntity shark = helper.spawn(DwurdySharksModEntities.BULL_SHARK.get(), 2, 3, 2);
      shark.setNoAi(true);
      Stomach.eat(shark, 3.0);
      float hurt = shark.getMaxHealth() - 5.0F;
      shark.setHealth(hurt);
      helper.runAfterDelay(200, () -> {
         helper.assertTrue(shark.getHealth() == hurt + 3.0F, "3 units healed " + (shark.getHealth() - hurt));
         helper.assertTrue(Stomach.content(shark) == 0.0, "left over " + Stomach.content(shark));
         shark.setHealth(shark.getMaxHealth());
         Stomach.eat(shark, 4.0);
         DwurdySharksConfig.STOMACH_DIGESTION_TICKS.set(20);
      });
      helper.runAfterDelay(250, () -> {
         double left = Stomach.content(shark);
         DwurdySharksConfig.STOMACH_DIGESTION_TICKS.set(1200);
         helper.assertTrue(left == 2.0, "after 50 ticks at 20 per unit it holds " + left + " of 4");
         helper.succeed();
      });
   }

   private static void openRoof(GameTestHelper helper) {
      for (int x = 0; x <= 5; x++) {
         for (int z = 0; z <= 5; z++) {
            helper.setBlock(new BlockPos(x, 5, z), Blocks.AIR);
            helper.setBlock(new BlockPos(x, 6, z), Blocks.AIR);
         }
      }
   }

   @SharkTest(batch = BATCH, timeoutTicks = 300)
   public static void guardianHuntsSharks(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      Guardian guardian = helper.spawn(EntityType.GUARDIAN, new Vec3(1.5, 1.5, 1.5));
      BullSharkEntity shark = helper.spawn(DwurdySharksModEntities.BULL_SHARK.get(), new Vec3(4.0, 4.0, 4.0));
      shark.setNoAi(true);
      // The alarm that every newcomer raises is another matter.
      guardian.setTarget(null);
      helper.succeedWhen(() -> helper.assertTrue(guardian.getTarget() == shark, "its target is " + guardian.getTarget()));
   }

   @SharkTest(batch = BATCH, timeoutTicks = 400)
   public static void dolphinEatsSardines(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      Dolphin dolphin = helper.spawn(EntityType.DOLPHIN, 2, 2, 2);
      dolphin.setHealth(3.0F);
      ItemEntity snack = drop(helper, DwurdySharksModItems.RAW_SARDINE.get(), 1, 3.5, 3.0, 3.5);
      snack.setNeverPickUp();
      helper.succeedWhen(() -> helper.assertTrue(snack.isRemoved() && dolphin.getHealth() > 3.0F, "the sardine is still there"));
   }

   // ---- effects ----

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void megaMouthSwallowsAtOnce(GameTestHelper helper) {
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 2, 2, 2);
      player.getFoodData().setFoodLevel(5);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COOKED_BEEF));
      player.startUsingItem(InteractionHand.MAIN_HAND);
      helper.assertTrue(player.getUseItemRemainingTicks() > 20, "without the effect a steak is gone at once");
      player.stopUsingItem();
      player.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.MEGA_MOUTH, 200));
      player.startUsingItem(InteractionHand.MAIN_HAND);
      helper.assertTrue(player.getUseItemRemainingTicks() == 1, "the steak takes " + player.getUseItemRemainingTicks() + " ticks");
      player.discard();
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 200)
   public static void vortexPullsItemsInWater(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      Mob bearer = dummy(helper, 1.5, 1.0, 1.5);
      bearer.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.VORTEX, 400));
      ItemEntity item = drop(helper, Items.GOLD_INGOT, 1, 4.5, 1.0, 4.5);
      helper.succeedWhen(() -> helper.assertTrue(item.distanceTo(bearer) < 1.5F, "the item is still " + item.distanceTo(bearer) + " blocks away"));
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void thresherChargesCarryThePlayer(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      ThresherSharkEntity shark = helper.spawn(DwurdySharksModEntities.THRESHER_SHARK.get(), 2, 2, 2);
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 3);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DwurdySharksModItems.FISH_BUCKET.get()));
      shark.mobInteract(player, InteractionHand.MAIN_HAND);
      helper.assertTrue(RiptideCharges.get(player) == 3, "feeding gave " + RiptideCharges.get(player) + " charges");
      shark.discard();
      player.baseTick();
      helper.assertTrue(!RiptideCharges.dash(player, new ItemStack(Items.BOW)), "a bow starts a dash");
      helper.assertTrue(!RiptideCharges.dash(player, new ItemStack(Items.COOKED_COD)), "food starts a dash");
      helper.assertTrue(RiptideCharges.dash(player, new ItemStack(Items.STICK)), "a stick starts no dash");
      helper.assertTrue(RiptideCharges.get(player) == 2, "a dash left " + RiptideCharges.get(player) + " charges");
      helper.assertTrue(player.getDeltaMovement().length() > 2.5, "the dash is too slow: " + player.getDeltaMovement().length());

      ServerPlayer reborn = DwurdySharksGameTests.placeSurvivalPlayer(helper, 3, 2, 3);
      NeoForge.EVENT_BUS.post(new PlayerEvent.Clone(reborn, player, false));
      helper.assertTrue(RiptideCharges.get(reborn) == 2, "the way back from the End costs charges");
      RiptideCharges.set(reborn, 0);
      NeoForge.EVENT_BUS.post(new PlayerEvent.Clone(reborn, player, true));
      helper.assertTrue(RiptideCharges.get(reborn) == 0, "charges survive death");
      player.discard();
      reborn.discard();
      helper.succeed();
   }

   // ---- weapons ----

   @SharkTest(batch = BATCH, timeoutTicks = 200)
   public static void seekingTridentHitsOneMonsterAfterTheOther(GameTestHelper helper) {
      ServerPlayer thrower = DwurdySharksGameTests.placeSurvivalPlayer(helper, 0, 8, 0);
      List<Mob> monsters = List.of(dummy(helper, 4.5, 8.0, 0.5), dummy(helper, 4.5, 8.0, 4.5), dummy(helper, 0.5, 8.0, 4.5));
      monsters.forEach(monster -> monster.setNoGravity(true));
      Villager bystander = helper.spawn(EntityType.VILLAGER, new Vec3(2.5, 8.0, 0.5));
      bystander.setNoAi(true);
      ThrownTrident trident = new ThrownTrident(helper.getLevel(), thrower, enchanted(helper, Items.TRIDENT, "dwurdysharks:seeking", 1));
      trident.shootFromRotation(thrower, 0.0F, -90.0F, 0.0F, 2.5F, 0.0F);
      helper.getLevel().addFreshEntity(trident);
      helper.succeedWhen(() -> {
         for (Mob monster : monsters) {
            helper.assertTrue(monster.getHealth() < monster.getMaxHealth(), "it missed " + monster.position());
         }
         helper.assertTrue(bystander.getHealth() == bystander.getMaxHealth(), "it hit the villager");
         thrower.discard();
      });
   }

   @SharkTest(batch = BATCH, timeoutTicks = 200)
   public static void ordinaryTridentHitsOnce(GameTestHelper helper) {
      ServerPlayer thrower = DwurdySharksGameTests.placeSurvivalPlayer(helper, 0, 8, 0);
      Mob first = dummy(helper, 2.5, 8.0, 0.5);
      Mob second = dummy(helper, 4.5, 8.0, 3.5);
      first.setNoGravity(true);
      second.setNoGravity(true);
      ThrownTrident trident = new ThrownTrident(helper.getLevel(), thrower, new ItemStack(Items.TRIDENT));
      trident.shootFromRotation(thrower, 0.0F, -90.0F, 0.0F, 2.5F, 0.0F);
      helper.getLevel().addFreshEntity(trident);
      helper.runAfterDelay(40, () -> {
         helper.assertTrue(first.getHealth() < first.getMaxHealth(), "it missed");
         helper.assertTrue(second.getHealth() == second.getMaxHealth(), "it flew on to a second victim");
         thrower.discard();
         helper.succeed();
      });
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void spetumLungesAtEveryoneInFront(GameTestHelper helper) {
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 2, 2, 1);
      ItemStack spetum = new ItemStack(DwurdySharksModItems.SPETUM.get());
      player.setItemInHand(InteractionHand.MAIN_HAND, spetum);
      Mob left = dummy(helper, 2.0, 2.0, 3.0);
      Mob right = dummy(helper, 3.0, 2.0, 3.0);
      Wolf pet = helper.spawn(EntityType.WOLF, new Vec3(2.5, 2.0, 2.8));
      pet.tame(player);
      pet.setNoAi(true);
      SpetumItem item = (SpetumItem)spetum.getItem();
      item.releaseUsing(spetum, helper.getLevel(), player, item.getUseDuration(spetum, player) - 5);
      helper.assertTrue(spetum.getDamageValue() == 0, "it lunges without a windup");
      item.releaseUsing(spetum, helper.getLevel(), player, item.getUseDuration(spetum, player) - 20);
      helper.assertTrue(left.getHealth() < left.getMaxHealth() && right.getHealth() < right.getMaxHealth(), "it hits only one of two");
      helper.assertTrue(pet.getHealth() == pet.getMaxHealth(), "it hits the player's own dog");
      helper.assertTrue(spetum.getDamageValue() == 1 && player.getCooldowns().isOnCooldown(spetum), "no wear or no cooldown");
      helper.assertTrue(player.getDeltaMovement().z > 0.5, "the player does not move forward");
      player.discard();
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void newEnchantmentsFitTheirWeapons(GameTestHelper helper) {
      ItemStack spetum = new ItemStack(DwurdySharksModItems.SPETUM.get());
      for (String wanted : List.of("sharpness", "sweeping_edge", "looting", "fire_aspect", "riptide", "impaling", "unbreaking")) {
         helper.assertTrue(spetum.supportsEnchantment(enchantment(helper, wanted)), "the spetum does not take " + wanted);
      }
      helper.assertTrue(!spetum.supportsEnchantment(enchantment(helper, "loyalty")), "the spetum takes loyalty, which would do nothing");
      ItemStack bow = new ItemStack(DwurdySharksModItems.MAELSTROM_BOW.get());
      for (String wanted : List.of("power", "punch", "flame", "infinity")) {
         helper.assertTrue(bow.supportsEnchantment(enchantment(helper, wanted)), "the maelstrom bow does not take " + wanted);
      }
      helper.assertTrue(new ItemStack(Items.TRIDENT).supportsEnchantment(enchantment(helper, "dwurdysharks:seeking")), "the trident does not take seeking");
      helper.succeed();
   }

   @SharkTest(batch = BATCH, timeoutTicks = 100)
   public static void maelstromBowUsesItsEnchantments(GameTestHelper helper) {
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 2, 2, 2);
      player.getInventory().setItem(9, new ItemStack(Items.ARROW, 5));
      ItemStack bow = enchanted(helper, DwurdySharksModItems.MAELSTROM_BOW.get(), "infinity", 1);
      bow.enchant(enchantment(helper, "flame"), 1);
      player.setItemInHand(InteractionHand.MAIN_HAND, bow);
      bow.releaseUsing(helper.getLevel(), player, bow.getUseDuration(player) - 30);
      helper.assertTrue(player.getInventory().getItem(9).getCount() == 5, "Infinity uses up arrows");
      List<SeekingArrowEntity> arrows = inArena(helper, SeekingArrowEntity.class);
      helper.assertTrue(arrows.size() == 1 && arrows.get(0).isOnFire(), "Flame does not set the arrow on fire");
      arrows.forEach(Entity::discard);

      ItemStack plain = new ItemStack(DwurdySharksModItems.MAELSTROM_BOW.get());
      player.setItemInHand(InteractionHand.MAIN_HAND, plain);
      plain.releaseUsing(helper.getLevel(), player, plain.getUseDuration(player) - 30);
      helper.assertTrue(player.getInventory().getItem(9).getCount() == 4, "a plain bow uses no arrow");
      inArena(helper, SeekingArrowEntity.class).forEach(Entity::discard);
      player.discard();
      helper.succeed();
   }

   // ---- settings ----

   @SharkTest(batch = CONFIG_BATCH, timeoutTicks = 100)
   public static void goblinSharksSpawnAtNight(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      long before = level.getOverworldClockTime();
      try {
         setDayTime(level, 6000L);
         level.updateSkyBrightness();
         helper.assertTrue(!DwurdySharksConfig.isSpawnDue(DwurdySharksModEntities.GOBLIN_SHARK.get(), level, level.getRandom()), "a goblin shark spawns at noon");
         helper.assertTrue(DwurdySharksConfig.isSpawnDue(DwurdySharksModEntities.BULL_SHARK.get(), level, level.getRandom()), "a bull shark does not spawn at noon");
         setDayTime(level, 18000L);
         level.updateSkyBrightness();
         helper.assertTrue(DwurdySharksConfig.isSpawnDue(DwurdySharksModEntities.GOBLIN_SHARK.get(), level, level.getRandom()), "no goblin shark spawns at midnight");
      } finally {
         setDayTime(level, before);
         level.updateSkyBrightness();
      }
      helper.succeed();
   }

   @SharkTest(batch = CONFIG_BATCH, timeoutTicks = 100)
   public static void raidsCanGoWithoutThalassogers(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      ThalassogerEntity raider = DwurdySharksModEntities.THALASSOGER.get().create(level, EntitySpawnReason.EVENT);
      raider.snapTo(helper.absoluteVec(new Vec3(2.5, 2.0, 2.5)));
      DwurdySharksConfig.THALASSOGERS_IN_RAIDS.set(false);
      try {
         EventHooks.finalizeMobSpawn(raider, level, level.getCurrentDifficultyAt(raider.blockPosition()), EntitySpawnReason.EVENT, null);
      } finally {
         DwurdySharksConfig.THALASSOGERS_IN_RAIDS.set(true);
      }
      helper.assertTrue(raider.isSpawnCancelled(), "the raid still brings a thalassoger");
      helper.runAfterDelay(3, () -> {
         helper.assertTrue(raider.isRemoved(), "the raid would wait for it");
         helper.succeed();
      });
   }

   @SharkTest(batch = CONFIG_BATCH, timeoutTicks = 100)
   public static void bensSharksStatsComeAndGo(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      WhaleSharkEntity shark = helper.spawn(DwurdySharksModEntities.WHALE_SHARK.get(), 2, 2, 2);
      double ours = shark.getMaxHealth();
      DwurdySharksConfig.BENS_SHARKS_STATS.set(true);
      try {
         ConfiguredAttributes.applyToLoaded(helper.getLevel().getServer());
         helper.assertTrue(shark.getMaxHealth() == 100.0F && shark.getHealth() == 100.0F, "health is " + shark.getHealth() + " of " + shark.getMaxHealth());
      } finally {
         DwurdySharksConfig.BENS_SHARKS_STATS.set(false);
         ConfiguredAttributes.applyToLoaded(helper.getLevel().getServer());
      }
      helper.assertTrue(shark.getMaxHealth() == ours && shark.getHealth() == ours, "the old values did not come back");
      shark.discard();
      helper.succeed();
   }
}
