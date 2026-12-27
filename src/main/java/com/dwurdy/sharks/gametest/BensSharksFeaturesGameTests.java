package com.dwurdy.sharks.gametest;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.effect.RiptideCharges;
import com.dwurdy.sharks.entity.AngelsharkEntity;
import com.dwurdy.sharks.entity.BullSharkEntity;
import com.dwurdy.sharks.entity.GreaterAxodileEntity;
import com.dwurdy.sharks.entity.LeopardSharkEntity;
import com.dwurdy.sharks.entity.MakoSharkEntity;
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
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** The animals, weapons and effects that came with Ben's Sharks 1.2.7 and 1.3.0. */
@GameTestHolder(DwurdySharksMod.MODID)
@PrefixGameTestTemplate(false)
public class BensSharksFeaturesGameTests {
   private static final String POOL = "dwurdysharksgametests.pool";
   private static final String BATCH = "bens_features";
   private static final String CONFIG_BATCH = "bens_features_config";

   private static ItemStack enchanted(GameTestHelper helper, Item item, String enchantment, int level) {
      ItemStack stack = new ItemStack(item);
      stack.enchant(enchantment(helper, enchantment), level);
      return stack;
   }

   private static Enchantment enchantment(GameTestHelper helper, String id) {
      Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation(id));
      helper.assertTrue(enchantment != null, "there is no enchantment " + id);
      return enchantment;
   }

   private static <T extends Entity> List<T> inArena(GameTestHelper helper, Class<T> type) {
      return helper.getLevel().getEntitiesOfClass(type, new AABB(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(8, 5, 8))).inflate(1.0));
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

   @GameTest(template = POOL, batch = BATCH)
   public static void shoalBecomesSardines(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      helper.spawn(DwurdySharksModEntities.SHOAL.get(), 2, 2, 2);
      helper.runAfterDelay(5, () -> {
         helper.assertTrue(inArena(helper, SardineEntity.class).size() == 6, "expected 6 sardines, found " + inArena(helper, SardineEntity.class).size());
         helper.assertTrue(inArena(helper, ShoalEntity.class).isEmpty(), "the shoal itself is still there");
         helper.succeed();
      });
   }

   @GameTest(template = POOL, batch = BATCH)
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

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 400)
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

   @GameTest(template = POOL, batch = BATCH)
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

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 600)
   public static void hungryAngelsharkHidesInTheSand(GameTestHelper helper) {
      sandFloor(helper);
      AngelsharkEntity shark = helper.spawn(DwurdySharksModEntities.ANGELSHARK.get(), 2, 3, 2);
      helper.succeedWhen(() -> helper.assertTrue(shark.isHidden(), "it does not hide"));
   }

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 1200)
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

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 300)
   public static void thresherWhipsWithItsTail(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      ThresherSharkEntity shark = helper.spawn(DwurdySharksModEntities.THRESHER_SHARK.get(), 2, 2, 2);
      Mob victim = dummy(helper, 3.5, 2.0, 3.5);
      shark.setTarget(victim);
      helper.succeedWhen(() -> helper.assertTrue(victim.getHealth() < victim.getMaxHealth(), "the victim is unhurt"));
   }

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 400)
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
      ball.setThrower(player.getUUID());
      helper.succeedWhen(() -> {
         helper.assertTrue(ball.getPersistentData().getString("dwurdysharks_thrown_by").equals(seaLion.getStringUUID()), "it does not play with the ball");
         helper.assertTrue(!lost.getPersistentData().contains("dwurdysharks_thrown_by"), "it played with something nobody threw");
         player.discard();
      });
   }

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 300)
   public static void seaLionEatsOneFishAtATime(GameTestHelper helper) {
      SeaLionEntity seaLion = helper.spawn(DwurdySharksModEntities.SEA_LION.get(), 2, 2, 2);
      ItemEntity fish = drop(helper, Items.COD, 5, 2.5, 2.0, 2.5);
      helper.succeedWhen(() -> {
         helper.assertTrue(Stomach.content(seaLion) > 0.0, "it ate nothing");
         helper.assertTrue(fish.getItem().getCount() == 4, fish.getItem().getCount() + " of 5 fish are left after the first bite");
      });
   }

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 100)
   public static void sardineFlopsOnLand(GameTestHelper helper) {
      SardineEntity sardine = helper.spawn(DwurdySharksModEntities.SARDINE.get(), 2, 2, 2);
      double[] lowest = {Double.MAX_VALUE};
      helper.succeedWhen(() -> {
         lowest[0] = Math.min(lowest[0], sardine.getY());
         helper.assertTrue(sardine.getY() > lowest[0] + 0.3, "it lies still");
      });
   }

   @GameTest(template = POOL, batch = BATCH)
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

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 100)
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

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 400)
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

   @GameTest(template = POOL, batch = CONFIG_BATCH, timeoutTicks = 300)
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

   @GameTest(template = POOL, batch = CONFIG_BATCH, timeoutTicks = 400)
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
            helper.setBlock(new BlockPos(x, 6, z), Blocks.AIR);
         }
      }
   }

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 300)
   public static void guardianHuntsSharks(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      Guardian guardian = helper.spawn(EntityType.GUARDIAN, new Vec3(1.5, 1.5, 1.5));
      BullSharkEntity shark = helper.spawn(DwurdySharksModEntities.BULL_SHARK.get(), new Vec3(4.0, 4.0, 4.0));
      shark.setNoAi(true);
      // The alarm that every newcomer raises is another matter.
      guardian.setTarget(null);
      helper.succeedWhen(() -> helper.assertTrue(guardian.getTarget() == shark, "its target is " + guardian.getTarget()));
   }

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 400)
   public static void dolphinEatsSardines(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      Dolphin dolphin = helper.spawn(EntityType.DOLPHIN, 2, 2, 2);
      dolphin.setHealth(3.0F);
      ItemEntity snack = drop(helper, DwurdySharksModItems.RAW_SARDINE.get(), 1, 3.5, 3.0, 3.5);
      snack.setNeverPickUp();
      helper.succeedWhen(() -> helper.assertTrue(snack.isRemoved() && dolphin.getHealth() > 3.0F, "the sardine is still there"));
   }

   // ---- effects ----

   @GameTest(template = POOL, batch = BATCH)
   public static void megaMouthSwallowsAtOnce(GameTestHelper helper) {
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 2, 2, 2);
      player.getFoodData().setFoodLevel(5);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COOKED_BEEF));
      player.startUsingItem(InteractionHand.MAIN_HAND);
      helper.assertTrue(player.getUseItemRemainingTicks() > 20, "without the effect a steak is gone at once");
      player.stopUsingItem();
      player.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.MEGA_MOUTH.get(), 200));
      player.startUsingItem(InteractionHand.MAIN_HAND);
      helper.assertTrue(player.getUseItemRemainingTicks() == 1, "the steak takes " + player.getUseItemRemainingTicks() + " ticks");
      player.discard();
      helper.succeed();
   }

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 200)
   public static void vortexPullsItemsInWater(GameTestHelper helper) {
      DwurdySharksGameTests.fillPool(helper);
      Mob bearer = dummy(helper, 1.5, 1.0, 1.5);
      bearer.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.VORTEX.get(), 400));
      ItemEntity item = drop(helper, Items.GOLD_INGOT, 1, 4.5, 1.0, 4.5);
      helper.succeedWhen(() -> helper.assertTrue(item.distanceTo(bearer) < 1.5F, "the item is still " + item.distanceTo(bearer) + " blocks away"));
   }

   @GameTest(template = POOL, batch = BATCH)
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
      MinecraftForge.EVENT_BUS.post(new PlayerEvent.Clone(reborn, player, false));
      helper.assertTrue(RiptideCharges.get(reborn) == 2, "the way back from the End costs charges");
      RiptideCharges.set(reborn, 0);
      MinecraftForge.EVENT_BUS.post(new PlayerEvent.Clone(reborn, player, true));
      helper.assertTrue(RiptideCharges.get(reborn) == 0, "charges survive death");
      player.discard();
      reborn.discard();
      helper.succeed();
   }

   // ---- weapons ----

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 200)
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

   @GameTest(template = POOL, batch = BATCH, timeoutTicks = 200)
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

   @GameTest(template = POOL, batch = BATCH)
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
      item.releaseUsing(spetum, helper.getLevel(), player, item.getUseDuration(spetum) - 5);
      helper.assertTrue(spetum.getDamageValue() == 0, "it lunges without a windup");
      item.releaseUsing(spetum, helper.getLevel(), player, item.getUseDuration(spetum) - 20);
      helper.assertTrue(left.getHealth() < left.getMaxHealth() && right.getHealth() < right.getMaxHealth(), "it hits only one of two");
      helper.assertTrue(pet.getHealth() == pet.getMaxHealth(), "it hits the player's own dog");
      helper.assertTrue(spetum.getDamageValue() == 1 && player.getCooldowns().isOnCooldown(item), "no wear or no cooldown");
      helper.assertTrue(player.getDeltaMovement().z > 0.5, "the player does not move forward");
      player.discard();
      helper.succeed();
   }

   @GameTest(template = POOL, batch = BATCH)
   public static void newEnchantmentsFitTheirWeapons(GameTestHelper helper) {
      ItemStack spetum = new ItemStack(DwurdySharksModItems.SPETUM.get());
      for (String wanted : List.of("sharpness", "sweeping", "looting", "fire_aspect", "riptide", "impaling", "unbreaking")) {
         helper.assertTrue(enchantment(helper, wanted).canEnchant(spetum), "the spetum does not take " + wanted);
      }
      helper.assertTrue(!enchantment(helper, "loyalty").canEnchant(spetum), "the spetum takes loyalty, which would do nothing");
      ItemStack bow = new ItemStack(DwurdySharksModItems.MAELSTROM_BOW.get());
      for (String wanted : List.of("power", "punch", "flame", "infinity")) {
         helper.assertTrue(enchantment(helper, wanted).canEnchant(bow), "the maelstrom bow does not take " + wanted);
      }
      helper.assertTrue(enchantment(helper, "dwurdysharks:seeking").canEnchant(new ItemStack(Items.TRIDENT)), "the trident does not take seeking");
      helper.succeed();
   }

   @GameTest(template = POOL, batch = BATCH)
   public static void maelstromBowUsesItsEnchantments(GameTestHelper helper) {
      ServerPlayer player = DwurdySharksGameTests.placeSurvivalPlayer(helper, 2, 2, 2);
      player.getInventory().setItem(9, new ItemStack(Items.ARROW, 5));
      ItemStack bow = enchanted(helper, DwurdySharksModItems.MAELSTROM_BOW.get(), "infinity", 1);
      bow.enchant(enchantment(helper, "flame"), 1);
      player.setItemInHand(InteractionHand.MAIN_HAND, bow);
      bow.releaseUsing(helper.getLevel(), player, bow.getUseDuration() - 30);
      helper.assertTrue(player.getInventory().getItem(9).getCount() == 5, "Infinity uses up arrows");
      List<SeekingArrowEntity> arrows = inArena(helper, SeekingArrowEntity.class);
      helper.assertTrue(arrows.size() == 1 && arrows.get(0).isOnFire(), "Flame does not set the arrow on fire");
      arrows.forEach(Entity::discard);

      ItemStack plain = new ItemStack(DwurdySharksModItems.MAELSTROM_BOW.get());
      player.setItemInHand(InteractionHand.MAIN_HAND, plain);
      plain.releaseUsing(helper.getLevel(), player, plain.getUseDuration() - 30);
      helper.assertTrue(player.getInventory().getItem(9).getCount() == 4, "a plain bow uses no arrow");
      inArena(helper, SeekingArrowEntity.class).forEach(Entity::discard);
      player.discard();
      helper.succeed();
   }

   // ---- settings ----

   @GameTest(template = POOL, batch = CONFIG_BATCH)
   public static void goblinSharksSpawnAtNight(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      long before = level.getDayTime();
      try {
         level.setDayTime(6000L);
         level.updateSkyBrightness();
         helper.assertTrue(!DwurdySharksConfig.isSpawnDue(DwurdySharksModEntities.GOBLIN_SHARK.get(), level, level.random), "a goblin shark spawns at noon");
         helper.assertTrue(DwurdySharksConfig.isSpawnDue(DwurdySharksModEntities.BULL_SHARK.get(), level, level.random), "a bull shark does not spawn at noon");
         level.setDayTime(18000L);
         level.updateSkyBrightness();
         helper.assertTrue(DwurdySharksConfig.isSpawnDue(DwurdySharksModEntities.GOBLIN_SHARK.get(), level, level.random), "no goblin shark spawns at midnight");
      } finally {
         level.setDayTime(before);
         level.updateSkyBrightness();
      }
      helper.succeed();
   }

   @GameTest(template = POOL, batch = CONFIG_BATCH)
   public static void raidsCanGoWithoutThalassogers(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      ThalassogerEntity raider = DwurdySharksModEntities.THALASSOGER.get().create(level);
      raider.moveTo(helper.absoluteVec(new Vec3(2.5, 2.0, 2.5)));
      DwurdySharksConfig.THALASSOGERS_IN_RAIDS.set(false);
      try {
         ForgeEventFactory.onFinalizeSpawn(raider, level, level.getCurrentDifficultyAt(raider.blockPosition()), MobSpawnType.EVENT, null, null);
      } finally {
         DwurdySharksConfig.THALASSOGERS_IN_RAIDS.set(true);
      }
      helper.assertTrue(raider.isSpawnCancelled(), "the raid still brings a thalassoger");
      helper.runAfterDelay(3, () -> {
         helper.assertTrue(raider.isRemoved(), "the raid would wait for it");
         helper.succeed();
      });
   }

   @GameTest(template = POOL, batch = CONFIG_BATCH)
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
