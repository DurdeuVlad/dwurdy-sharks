package com.dwurdy.sharks.gametest;

import com.dwurdy.sharks.DwurdySharksMod;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Compares the mod with {@code gametest/behaviour.txt}, which was written by version 1.6.1. Rewriting code must not
 * change that text. A wanted change of the game does: then copy {@code behaviour-now.txt} from the run directory over
 * it, and the difference in the pull request shows exactly what players will notice.
 */
@GameTestHolder(DwurdySharksMod.MODID)
@PrefixGameTestTemplate(false)
public class BehaviourGameTests {
   private static final String EXPECTED = "/gametest/behaviour.txt";
   /**
    * Game tests stand at a random place, often millions of blocks out, where positions are rounded more coarsely. The
    * record is made at the centre of the world instead, far from the other tests' pools.
    */
   private static final BlockPos CORNER = new BlockPos(0, 40, 0);
   private static final BlockPos WATER = CORNER.offset(2, 2, 2);
   private static final BlockPos LAND = CORNER.offset(2, 7, 2);
   /** Part of the wall, two blocks from {@link #WATER}. */
   private static final BlockPos LAMP = CORNER.offset(0, 2, 2);
   private static final int CHUNKS = 2;
   /** An angelshark that got a fish bucket looks for sand up to 32 blocks away. */
   private static final int CLEAR = 32;
   private static final int CLEAR_BELOW = 34;
   private static final int LOGGED_DIFFERENCES = 20;

   @GameTest(template = "dwurdysharksgametests.pool", batch = "behaviour", timeoutTicks = 3000)
   public static void behavesLikeTheRecord(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      loadChunks(level, true);
      helper.startSequence().thenIdle(40).thenExecute(() -> {
         DwurdySharksGameTests.fillTestBiome(helper, Biomes.OCEAN, new AABB(CORNER).expandTowards(8.0, 8.0, 8.0));
         clearTerrain(level);
         build(level, Blocks.STONE.defaultBlockState(), Blocks.WATER.defaultBlockState());
         level.setBlockAndUpdate(LAMP, Blocks.SEA_LANTERN.defaultBlockState());
      }).thenWaitUntil(() -> {
         // Animals look for a way beyond the tank too, and a chunk that is still loading looks empty and dark to them.
         for (int x = -CHUNKS; x <= CHUNKS; x++) {
            for (int z = -CHUNKS; z <= CHUNKS; z++) {
               LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
               helper.assertTrue(chunk != null && chunk.isLightCorrect(), "chunk " + x + " " + z + " is not ready");
            }
         }
         // Light is worked out on another thread, and some animals only spawn where it is bright.
         helper.assertTrue(level.getBrightness(LightLayer.BLOCK, WATER) == 13 && level.getBrightness(LightLayer.SKY, WATER) == 0,
            "the light in the tank is not settled");
      }).thenExecute(() -> {
         List<String> now;
         try {
            now = new BehaviourRecorder(level, WATER, LAND).record();
         } finally {
            build(level, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState());
            loadChunks(level, false);
         }
         compare(helper, now);
      }).thenSucceed();
   }

   private static void compare(GameTestHelper helper, List<String> now) {
      Path written = Path.of("behaviour-now.txt");
      List<String> expected;
      try {
         Files.write(written, now);
         expected = expected();
      } catch (IOException e) {
         throw new UncheckedIOException(e);
      }
      String section = "";
      List<String> differences = new ArrayList<>();
      for (int i = 0; i < Math.max(now.size(), expected.size()); i++) {
         String is = i < now.size() ? now.get(i) : "(end)";
         String was = i < expected.size() ? expected.get(i) : "(end)";
         if (is.startsWith("[")) {
            section = is;
         }
         if (!is.equals(was)) {
            differences.add("line " + (i + 1) + " in " + section + " was <" + was + "> and is now <" + is + ">");
         }
      }
      // The log is all that is left of a run on GitHub, so it has to say enough to find the cause.
      differences.stream().limit(LOGGED_DIFFERENCES).forEach(DwurdySharksMod.LOGGER::error);
      if (!differences.isEmpty()) {
         helper.fail(differences.size() + " lines differ from the record, first " + differences.get(0) + ", see " + written.toAbsolutePath());
      }
   }

   private static void loadChunks(ServerLevel level, boolean load) {
      for (int x = -CHUNKS; x <= CHUNKS; x++) {
         for (int z = -CHUNKS; z <= CHUNKS; z++) {
            level.setChunkForced(x, z, load);
         }
      }
   }

   /** Forge runs game tests in an ordinary world of a random seed on 1.20.1, so there can be a hill or a sea here. */
   private static void clearTerrain(ServerLevel level) {
      BlockPos top = CORNER.offset(5 + CLEAR, 0, 5 + CLEAR).atY(level.getMaxBuildHeight() - 1);
      for (BlockPos pos : BlockPos.betweenClosed(CORNER.offset(-CLEAR, -CLEAR_BELOW, -CLEAR), top)) {
         if (!level.isEmptyBlock(pos)) {
            // No updates, or the sea around would flow back in.
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
         }
      }
   }

   /** A sealed stone tank of 4 x 4 x 4 blocks of water, with its roof as the dry place. */
   private static void build(ServerLevel level, BlockState shell, BlockState inside) {
      for (BlockPos pos : BlockPos.betweenClosed(CORNER, CORNER.offset(5, 6, 5))) {
         BlockPos in = pos.subtract(CORNER);
         boolean wall = in.getX() % 5 == 0 || in.getZ() % 5 == 0 || in.getY() % 6 == 0;
         level.setBlockAndUpdate(pos, wall ? shell : in.getY() < 5 ? inside : Blocks.AIR.defaultBlockState());
      }
   }

   private static List<String> expected() throws IOException {
      try (InputStream in = BehaviourGameTests.class.getResourceAsStream(EXPECTED)) {
         return in == null ? List.of() : new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList();
      }
   }
}
