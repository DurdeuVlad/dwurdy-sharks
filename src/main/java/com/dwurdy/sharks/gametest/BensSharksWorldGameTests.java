package com.dwurdy.sharks.gametest;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.compat.LegacyBensSharksSaves;
import com.dwurdy.sharks.init.DwurdySharksModBlocks;
import com.dwurdy.sharks.init.DwurdySharksModGameRules;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Worlds saved with Ben's Sharks, whose ids start with {@code benssharks}, must open with everything in place. */
@GameTestHolder(DwurdySharksMod.MODID)
@PrefixGameTestTemplate(false)
public class BensSharksWorldGameTests {
   /** Forge remaps the other ids only while it loads a world that has them: tools/ci-legacy-migration.sh does that. */
   @GameTest(template = "dwurdysharksgametests.pool", batch = "bens_sharks", timeoutTicks = 100)
   public static void oldPlushesKeepWhatIsInside(GameTestHelper helper) throws CommandSyntaxException {
      CompoundTag plush = TagParser.parseTag("""
         {id:"benssharks:shark_plush_block",x:0,y:0,z:0,Items:[{Slot:0b,id:"minecraft:diamond",Count:12b}]}""");
      BlockEntity loaded = BlockEntity.loadStatic(
         BlockPos.ZERO, DwurdySharksModBlocks.SHARK_PLUSH_BLOCK.get().defaultBlockState(), plush);
      helper.assertTrue(loaded != null, "the plush does not load");
      String saved = loaded.saveWithFullMetadata().toString();
      helper.assertTrue(saved.contains("dwurdysharks:shark_plush_block") && saved.contains("Count:12b"), "the plush lost its items: " + saved);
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
         helper.assertTrue(Files.readString(file).equals("{\"dwurdysharks:the_meg\":{\"done\":true},\"minecraft:story/root\":{\"done\":true}}"), "advancements came over wrong");
         helper.assertFalse(LegacyBensSharksSaves.renameAdvancements(file), "renamed twice");
      } finally {
         Files.delete(file);
      }
      helper.succeed();
   }
}
