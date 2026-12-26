package net.mcreator.sharks;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.mcreator.sharks.entity.behavior.ConfiguredAttributes;
import net.mcreator.sharks.gametest.SteadyConfig;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModArmorMaterials;
import net.mcreator.sharks.init.DwurdySharksModBlockEntities;
import net.mcreator.sharks.init.DwurdySharksModBlocks;
import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.mcreator.sharks.init.DwurdySharksModGameRules;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.mcreator.sharks.init.DwurdySharksModPotions;
import net.mcreator.sharks.init.DwurdySharksModSounds;
import net.mcreator.sharks.init.DwurdySharksModTabs;
import net.mcreator.sharks.item.SharkBucketItem;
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
      DwurdySharksModArmorMaterials.REGISTRY.register(modEventBus);
      DwurdySharksModItems.REGISTRY.register(modEventBus);
      DwurdySharksModEntities.REGISTRY.register(modEventBus);
      DwurdySharksModTabs.REGISTRY.register(modEventBus);
      DwurdySharksModPotions.REGISTRY.register(modEventBus);
      DwurdySharksModMobEffects.REGISTRY.register(modEventBus);
      DwurdySharksModGameRules.register();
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
