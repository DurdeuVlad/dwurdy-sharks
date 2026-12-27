package com.dwurdy.sharks.gametest;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.compat.LegacyBensSharksIds;
import com.dwurdy.sharks.compat.LegacyBensSharksSaves;
import com.dwurdy.sharks.compat.WorldUpgradeIds;
import com.dwurdy.sharks.init.DwurdySharksModBlocks;
import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.dwurdy.sharks.init.DwurdySharksModGameRules;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModPotions;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Worlds saved with Ben's Sharks, whose ids start with {@code benssharks}, must open with everything in place. */
@GameTestHolder(DwurdySharksMod.MODID)
@PrefixGameTestTemplate(false)
public class BensSharksWorldGameTests {
   private static final List<Registry<?>> REGISTRIES = List.of(
      BuiltInRegistries.ENTITY_TYPE, BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK, BuiltInRegistries.BLOCK_ENTITY_TYPE,
      BuiltInRegistries.MOB_EFFECT, BuiltInRegistries.POTION, BuiltInRegistries.SOUND_EVENT
   );

   @GameTest(template = "dwurdysharksgametests.pool", batch = "bens_sharks", timeoutTicks = 100)
   public static void everyOldIdFindsItsSuccessor(GameTestHelper helper) {
      for (Registry<?> registry : REGISTRIES) {
         List<ResourceLocation> ours = registry.keySet().stream().filter(id -> id.getNamespace().equals(DwurdySharksMod.MODID)).toList();
         helper.assertTrue(!ours.isEmpty(), "nothing of the mod in " + registry.key().location());
         for (ResourceLocation id : ours) {
            helper.assertTrue(registry.get(old(id.getPath())) == registry.get(id), registry.key().location() + ": no way from the old id to " + id);
            LegacyBensSharksIds.RENAMED.forEach((before, now) -> helper.assertTrue(
               !now.equals(id.getPath()) || registry.get(old(before)) == registry.get(id), registry.key().location() + ": no way from " + before + " to " + id));
         }
      }
      helper.succeed();
   }

   private static ResourceLocation old(String path) {
      return ResourceLocation.fromNamespaceAndPath(LegacyBensSharksIds.NAMESPACE, path);
   }

   @GameTest(template = "dwurdysharksgametests.pool", batch = "bens_sharks", timeoutTicks = 100)
   public static void worldUpgradeKnowsTheOldIds(GameTestHelper helper) {
      WorldUpgradeIds.ENTITIES.forEach(id -> helper.assertTrue(
         WorldUpgradeIds.BENS_ENTITIES.contains(id.replace(DwurdySharksMod.MODID, LegacyBensSharksIds.NAMESPACE)), id + " is missing for worlds of Ben's Sharks"));
      WorldUpgradeIds.BLOCK_ENTITIES.forEach(id -> helper.assertTrue(
         WorldUpgradeIds.BENS_BLOCK_ENTITIES.contains(id.replace(DwurdySharksMod.MODID, LegacyBensSharksIds.NAMESPACE)), id + " is missing for worlds of Ben's Sharks"));
      helper.succeed();
   }

   @GameTest(template = "dwurdysharksgametests.pool", batch = "bens_sharks", timeoutTicks = 100)
   public static void oldGearKeepsItsEnchantments(GameTestHelper helper) throws CommandSyntaxException {
      HolderLookup.Provider registries = helper.getLevel().registryAccess();
      ItemStack club = ItemStack.parseOptional(registries, TagParser.parseTag("""
         {id:"benssharks:shark_tooth_club",count:1,components:{"minecraft:damage":5,
         "minecraft:enchantments":{levels:{"benssharks:serrated":1,"minecraft:sharpness":4}}}}"""));
      helper.assertTrue(club.is(DwurdySharksModItems.SHARK_TOOTH_CLUB.get()) && club.getDamageValue() == 5, "club came over wrong: " + club);
      helper.assertValueEqual(club.getEnchantments().size(), 2, "enchantments on the club");
      helper.assertTrue(club.save(registries).toString().contains("dwurdysharks:serrated"), "Serrated is not saved under its new id");
      ItemStack potion = ItemStack.parseOptional(registries, TagParser.parseTag("""
         {id:"minecraft:potion",count:1,components:{"minecraft:potion_contents":{potion:"benssharks:frenzy_potion"}}}"""));
      helper.assertTrue(potion.has(DataComponents.POTION_CONTENTS)
         && potion.get(DataComponents.POTION_CONTENTS).is(DwurdySharksModPotions.FRENZY_POTION), "potion came over wrong: " + potion);
      helper.succeed();
   }

   /** Ben's Sharks 1.3.0 renamed the great white, and it has animals that we do not. Chunk as Minecraft 1.20.1 saved it. */
   @GameTest(template = "dwurdysharksgametests.pool", batch = "bens_sharks", timeoutTicks = 100)
   public static void oldMobsAndTheirNeighboursKeepTheirGear(GameTestHelper helper) throws CommandSyntaxException {
      CompoundTag chunk = TagParser.parseTag("""
         {DataVersion:3465,Position:[I;0,0],Entities:[{id:"benssharks:goblin_shark"},
         {id:"benssharks:greatwhite_shark",CustomName:'"Bruce"',ActiveEffects:[{Id:1,"forge:id":"benssharks:frenzy",Duration:900}],
         HandItems:[{id:"benssharks:maelstrom",Count:1b,tag:{Enchantments:[{id:"benssharks:serrated",lvl:1s}]}},{}]},
         {id:"minecraft:zombie",HandItems:[{id:"minecraft:diamond_sword",Count:1b,tag:{Damage:9}},{}]}]}""");
      ListTag mobs = DataFixTypes.ENTITY_CHUNK.updateToCurrentVersion(DataFixers.getDataFixer(), chunk, 3465).getList("Entities", Tag.TAG_COMPOUND);
      Entity shark = EntityType.create(mobs.getCompound(1), helper.getLevel()).orElse(null);
      helper.assertTrue(shark != null && shark.getType() == DwurdySharksModEntities.GREATWHITESHARK.get(), "the great white is gone");
      helper.assertTrue(shark.getCustomName() != null && shark.getCustomName().getString().equals("Bruce"), "the great white lost its name");
      ItemStack held = shark.getWeaponItem();
      helper.assertTrue(held != null && held.is(DwurdySharksModItems.MAELSTROM.get()) && held.isEnchanted(), "the great white lost its item: " + held);
      CompoundTag sword = mobs.getCompound(2).getList("HandItems", Tag.TAG_COMPOUND).getCompound(0);
      helper.assertValueEqual(ItemStack.parseOptional(helper.getLevel().registryAccess(), sword).getDamageValue(), 9, "damage on the sword beside it");
      helper.succeed();
   }

   @GameTest(template = "dwurdysharksgametests.pool", batch = "bens_sharks", timeoutTicks = 100)
   public static void oldPlushesKeepWhatIsInside(GameTestHelper helper) throws CommandSyntaxException {
      CompoundTag plush = TagParser.parseTag("""
         {id:"benssharks:shark_plush_block",x:0,y:0,z:0,Items:[{Slot:0b,id:"benssharks:shark_tooth",count:12}]}""");
      BlockEntity loaded = BlockEntity.loadStatic(
         BlockPos.ZERO, DwurdySharksModBlocks.SHARK_PLUSH_BLOCK.get().defaultBlockState(), plush, helper.getLevel().registryAccess());
      helper.assertTrue(loaded != null, "the plush does not load");
      String saved = loaded.saveWithFullMetadata(helper.getLevel().registryAccess()).toString();
      helper.assertTrue(saved.contains("dwurdysharks:shark_tooth") && saved.contains("count:12"), "the plush lost its items: " + saved);
      helper.succeed();
   }

   @GameTest(template = "dwurdysharksgametests.pool", batch = "bens_sharks", timeoutTicks = 100)
   public static void oldGameRuleStays(GameTestHelper helper) {
      MinecraftServer server = helper.getLevel().getServer();
      GameRules.BooleanValue rule = server.getGameRules().getRule(DwurdySharksModGameRules.AGGRESSIVE_SHARKS);
      boolean before = rule.get();
      CompoundTag saved = new CompoundTag();
      helper.assertFalse(LegacyBensSharksSaves.applyGameRule(saved, server), "a rule came out of nowhere");
      saved.putString("aggressiveSharks", Boolean.toString(!before));
      boolean found = LegacyBensSharksSaves.applyGameRule(saved, server);
      boolean after = rule.get();
      rule.set(before, server);
      helper.assertTrue(found && after != before, "the old game rule was not carried over");
      helper.succeed();
   }

   @GameTest(template = "dwurdysharksgametests.pool", batch = "bens_sharks", timeoutTicks = 100)
   public static void oldAdvancementsAreRenamedOnce(GameTestHelper helper) throws IOException {
      Path file = Files.createTempFile("advancements", ".json");
      try {
         Files.writeString(file, "{\"benssharks:the_meg\":{\"done\":true},\"minecraft:story/root\":{\"done\":true}}");
         helper.assertTrue(LegacyBensSharksSaves.renameAdvancements(file), "nothing was renamed");
         helper.assertValueEqual(Files.readString(file), "{\"dwurdysharks:the_meg\":{\"done\":true},\"minecraft:story/root\":{\"done\":true}}", "advancements");
         helper.assertFalse(LegacyBensSharksSaves.renameAdvancements(file), "renamed twice");
      } finally {
         Files.delete(file);
      }
      helper.succeed();
   }
}
