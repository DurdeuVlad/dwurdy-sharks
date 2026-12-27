package com.dwurdy.sharks;

import com.dwurdy.sharks.command.ConfigEdits;
import com.dwurdy.sharks.compat.LegacyBensSharksIds;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksModBiomeModifiers;
import com.dwurdy.sharks.init.DwurdySharksModBlockEntities;
import com.dwurdy.sharks.init.DwurdySharksModBlocks;
import com.dwurdy.sharks.init.DwurdySharksModEnchantments;
import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.dwurdy.sharks.init.DwurdySharksModGameRules;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModLootModifiers;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import com.dwurdy.sharks.init.DwurdySharksModPotions;
import com.dwurdy.sharks.init.DwurdySharksModSounds;
import com.dwurdy.sharks.init.DwurdySharksModTabs;
import com.dwurdy.sharks.item.SharkBucketItem;
import com.dwurdy.sharks.network.LegacySyncMessage;
import com.dwurdy.sharks.network.RiptideChargesPayload;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("dwurdysharks")
public class DwurdySharksMod {
   public static final Logger LOGGER = LogManager.getLogger(DwurdySharksMod.class);
   public static final String MODID = "dwurdysharks";
   private static final Collection<DelayedWork> WORK_QUEUE = new ConcurrentLinkedQueue<>();

   public DwurdySharksMod() {
      IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
      MinecraftForge.EVENT_BUS.register(this);
      ConfigEdits.register();
      LegacySyncMessage.register();
      RiptideChargesPayload.register();
      modEventBus.addListener(DwurdySharksMod::onConfigLoaded);
      modEventBus.addListener(DwurdySharksMod::onConfigUnloaded);
      DwurdySharksModSounds.REGISTRY.register(modEventBus);
      DwurdySharksModBlocks.REGISTRY.register(modEventBus);
      DwurdySharksModBlockEntities.REGISTRY.register(modEventBus);
      DwurdySharksModItems.REGISTRY.register(modEventBus);
      DwurdySharksModEntities.REGISTRY.register(modEventBus);
      DwurdySharksModTabs.REGISTRY.register(modEventBus);
      DwurdySharksModEnchantments.REGISTRY.register(modEventBus);
      DwurdySharksModBiomeModifiers.REGISTRY.register(modEventBus);
      DwurdySharksModLootModifiers.REGISTRY.register(modEventBus);
      DwurdySharksModPotions.REGISTRY.register(modEventBus);
      DwurdySharksModMobEffects.REGISTRY.register(modEventBus);
      modEventBus.addListener(LegacyBensSharksIds::aliasBlockEntities);
      DwurdySharksModGameRules.register();
      modEventBus.addListener(DwurdySharksMod::registerDispenserBehaviors);
   }

   private static void onConfigLoaded(ModConfigEvent.Loading event) {
      if (event.getConfig().getSpec() != DwurdySharksConfig.SPEC) {
         return;
      }
      ConfigEdits.loaded(event.getConfig().getConfigData());
      if (DwurdySharksConfig.CONFIG_VERSION.get() > DwurdySharksConfig.CURRENT_CONFIG_VERSION) {
         LOGGER.warn("dwurdysharks-server.toml has configVersion {} but this build understands {}; unknown keys are ignored.",
            DwurdySharksConfig.CONFIG_VERSION.get(), DwurdySharksConfig.CURRENT_CONFIG_VERSION);
      }
   }

   private static void onConfigUnloaded(ModConfigEvent.Unloading event) {
      if (event.getConfig().getSpec() == DwurdySharksConfig.SPEC) {
         ConfigEdits.unloading();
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
   public void onServerTick(TickEvent.ServerTickEvent event) {
      if (event.phase != TickEvent.Phase.END) {
         return;
      }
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
