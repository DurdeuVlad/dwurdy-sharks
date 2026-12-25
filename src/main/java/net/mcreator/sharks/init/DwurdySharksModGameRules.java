package net.mcreator.sharks.init;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.serialization.Codec;
import java.util.function.ToIntFunction;
import net.mcreator.sharks.DwurdySharksMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DwurdySharksModGameRules {
   public static final DeferredRegister<GameRule<?>> REGISTRY = DeferredRegister.create(Registries.GAME_RULE, DwurdySharksMod.MODID);
   public static final DeferredHolder<GameRule<?>, GameRule<Boolean>> AGGRESSIVE_SHARKS = bool("aggressive_sharks", false);
   public static final DeferredHolder<GameRule<?>, GameRule<Integer>> LARGE_SHARK_LOCAL_CAP = integer("large_shark_local_cap", 24);
   public static final DeferredHolder<GameRule<?>, GameRule<Integer>> AMBIENT_FISH_LOCAL_CAP = integer("ambient_fish_local_cap", 64);
   public static final DeferredHolder<GameRule<?>, GameRule<Integer>> SPAWN_CAP_RADIUS = integer("spawn_cap_radius", 128);
   public static final DeferredHolder<GameRule<?>, GameRule<Boolean>> ENFORCE_CAP_FOR_MANUAL_SPAWNS = bool("enforce_cap_for_manual_spawns", true);
   public static final DeferredHolder<GameRule<?>, GameRule<Integer>> LARGE_SHARK_GLOBAL_CAP = integer("large_shark_global_cap", -1);
   public static final DeferredHolder<GameRule<?>, GameRule<Integer>> AMBIENT_FISH_GLOBAL_CAP = integer("ambient_fish_global_cap", -1);

   private static DeferredHolder<GameRule<?>, GameRule<Boolean>> bool(String name, boolean defaultValue) {
      return register(name, GameRuleType.BOOL, BoolArgumentType.bool(), GameRuleTypeVisitor::visitBoolean, Codec.BOOL, value -> value ? 1 : 0, defaultValue);
   }

   private static DeferredHolder<GameRule<?>, GameRule<Integer>> integer(String name, int defaultValue) {
      return register(name, GameRuleType.INT, IntegerArgumentType.integer(), GameRuleTypeVisitor::visitInteger, Codec.INT, value -> value, defaultValue);
   }

   private static <T> DeferredHolder<GameRule<?>, GameRule<T>> register(
      String name, GameRuleType type, ArgumentType<T> argument, GameRules.VisitorCaller<T> visitor, Codec<T> codec, ToIntFunction<T> commandResult, T defaultValue
   ) {
      return REGISTRY.register(
         name, () -> new GameRule<>(GameRuleCategory.MOBS, type, argument, visitor, codec, commandResult, defaultValue, FeatureFlagSet.of())
      );
   }
}
