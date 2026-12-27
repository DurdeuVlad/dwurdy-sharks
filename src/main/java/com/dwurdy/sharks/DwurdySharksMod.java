package com.dwurdy.sharks;

import com.dwurdy.sharks.compat.LegacyBensSharksIds;
import com.dwurdy.sharks.entity.behavior.ConfiguredAttributes;
import com.dwurdy.sharks.gametest.SteadyConfig;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksModBlockEntities;
import com.dwurdy.sharks.init.DwurdySharksModBlocks;
import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.dwurdy.sharks.init.DwurdySharksModGameRules;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import com.dwurdy.sharks.init.DwurdySharksModNumberProviders;
import com.dwurdy.sharks.init.DwurdySharksModPotions;
import com.dwurdy.sharks.init.DwurdySharksModSounds;
import com.dwurdy.sharks.init.DwurdySharksModTabs;
import com.dwurdy.sharks.item.SharkBucketItem;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("dwurdysharks")
public class DwurdySharksMod {
   public static final Logger LOGGER = LogManager.getLogger(DwurdySharksMod.class);
   public static final String MODID = "dwurdysharks";
   private static final Collection<DelayedWork> WORK_QUEUE = new ConcurrentLinkedQueue<>();

   public DwurdySharksMod(IEventBus modEventBus, ModContainer modContainer) {
      NeoForge.EVENT_BUS.register(this);
      modContainer.registerConfig(ModConfig.Type.SERVER, DwurdySharksConfig.SPEC);
      modEventBus.addListener(DwurdySharksMod::onConfigLoaded);
      modEventBus.addListener(DwurdySharksMod::onConfigChanged);
      SteadyConfig.register(modEventBus);
      DwurdySharksModSounds.REGISTRY.register(modEventBus);
      DwurdySharksModBlocks.REGISTRY.register(modEventBus);
      DwurdySharksModBlockEntities.REGISTRY.register(modEventBus);
      DwurdySharksModItems.REGISTRY.register(modEventBus);
      DwurdySharksModEntities.REGISTRY.register(modEventBus);
      DwurdySharksModTabs.REGISTRY.register(modEventBus);
      DwurdySharksModPotions.REGISTRY.register(modEventBus);
      DwurdySharksModMobEffects.REGISTRY.register(modEventBus);
      Stream.of(DwurdySharksModSounds.REGISTRY, DwurdySharksModBlocks.REGISTRY, DwurdySharksModBlockEntities.REGISTRY, DwurdySharksModItems.REGISTRY,
         DwurdySharksModEntities.REGISTRY, DwurdySharksModPotions.REGISTRY, DwurdySharksModMobEffects.REGISTRY).forEach(LegacyBensSharksIds::addAliases);
      DwurdySharksModGameRules.REGISTRY.register(modEventBus);
      DwurdySharksModNumberProviders.REGISTRY.register(modEventBus);
      modEventBus.addListener(DwurdySharksMod::registerDispenserBehaviors);
   }

   private static void onConfigLoaded(ModConfigEvent.Loading event) {
      if (event.getConfig().getSpec() == DwurdySharksConfig.SPEC
         && DwurdySharksConfig.CONFIG_VERSION.get() > DwurdySharksConfig.CURRENT_CONFIG_VERSION) {
         LOGGER.warn("dwurdysharks-server.toml has configVersion {} but this build understands {}; unknown keys are ignored.",
            DwurdySharksConfig.CONFIG_VERSION.get(), DwurdySharksConfig.CURRENT_CONFIG_VERSION);
      }
   }

   /** Fires for a command and for a hand-edited file, the latter on the thread that watches the file. */
   private static void onConfigChanged(ModConfigEvent.Reloading event) {
      MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
      if (event.getConfig().getSpec() == DwurdySharksConfig.SPEC && server != null) {
         server.execute(() -> ConfiguredAttributes.applyToLoaded(server));
      }
   }

   /** Mods set up in parallel and the dispenser registry is a plain map, hence enqueueWork. */
   private static void registerDispenserBehaviors(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> DwurdySharksModItems.REGISTRY.getEntries().forEach(holder -> {
         if (holder.get() instanceof SharkBucketItem bucket) {
            bucket.registerDispenserBehavior();
         }
      }));
   }

   // ---- work for a later tick ----

   public static void queueServerWork(int ticks, Runnable action) {
      if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
         WORK_QUEUE.add(new DelayedWork(action, ticks));
      }
   }

   public static int getPendingServerWork() {
      return WORK_QUEUE.size();
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent.Post event) {
      List<DelayedWork> due = WORK_QUEUE.stream().filter(work -> --work.ticksLeft == 0).toList();
      WORK_QUEUE.removeAll(due);
      due.forEach(work -> work.action.run());
   }

   /** Queued work holds on to entities, and through them to the whole world, so it must not outlive the server. */
   @SubscribeEvent
   public void onServerStopped(ServerStoppedEvent event) {
      WORK_QUEUE.clear();
   }

   private static final class DelayedWork {
      private final Runnable action;
      private int ticksLeft;

      private DelayedWork(Runnable action, int ticks) {
         this.action = action;
         this.ticksLeft = ticks;
      }
   }
}
