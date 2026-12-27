package com.dwurdy.sharks.gametest;

import com.dwurdy.sharks.DwurdySharksMod;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Puts every {@link SharkTest} method into the game test registries. Does nothing in a normal game. */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public final class SharkTestRegistration {
   private static final List<Class<?>> TEST_CLASSES = List.of(BehaviourGameTests.class, BensSharksFeaturesGameTests.class, BensSharksWorldGameTests.class, CustomizationGameTests.class, DwurdySharksGameTests.class, StabilityGameTests.class);
   private static final Identifier POOL = id("dwurdysharksgametests.pool");

   private SharkTestRegistration() {
   }

   @SubscribeEvent
   public static void registerFunctions(RegisterEvent event) {
      if (GameTestHooks.isGametestEnabled()) {
         event.register(Registries.TEST_FUNCTION, helper -> tests().forEach(method -> helper.register(id(method), call(method))));
      }
   }

   @SubscribeEvent
   public static void registerTests(RegisterGameTestsEvent event) {
      Map<String, Holder<TestEnvironmentDefinition<?>>> batches = new HashMap<>();
      tests().forEach(method -> {
         SharkTest test = method.getAnnotation(SharkTest.class);
         Holder<TestEnvironmentDefinition<?>> batch = batches.computeIfAbsent(test.batch(), name -> event.registerEnvironment(id(name)));
         event.registerTest(
            id(method),
            data -> new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(method)), data),
            new TestData<>(batch, POOL, test.timeoutTicks(), 0, test.required())
         );
      });
   }

   private static Stream<Method> tests() {
      return TEST_CLASSES.stream()
         .flatMap(type -> Arrays.stream(type.getDeclaredMethods()))
         .filter(method -> method.isAnnotationPresent(SharkTest.class))
         .sorted(Comparator.comparing(Method::getName));
   }

   private static Consumer<GameTestHelper> call(Method method) {
      return helper -> {
         try {
            method.invoke(null, helper);
         } catch (InvocationTargetException e) {
            // The framework only reports a failed assertion when it sees the original exception.
            if (e.getCause() instanceof RuntimeException failure) {
               throw failure;
            }
            throw new IllegalStateException(e.getCause());
         } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
         }
      };
   }

   private static Identifier id(Method method) {
      return id(method.getName().replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT));
   }

   private static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, path);
   }
}
