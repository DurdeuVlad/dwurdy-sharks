package net.mcreator.sharks;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.mcreator.sharks.gametest.SteadyConfig;
import net.mcreator.sharks.init.DwurdySharksModBlockEntities;
import net.mcreator.sharks.init.DwurdySharksModBlocks;
import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.mcreator.sharks.init.DwurdySharksModGameRules;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.mcreator.sharks.init.DwurdySharksModNumberProviders;
import net.mcreator.sharks.init.DwurdySharksModPotions;
import net.mcreator.sharks.init.DwurdySharksModSounds;
import net.mcreator.sharks.init.DwurdySharksModTabs;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.item.SharkBucketItem;
import net.mcreator.sharks.procedures.ConfigAttributeProcedure;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Tuple;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("dwurdysharks")
public class DwurdySharksMod {
   public static final Logger LOGGER = LogManager.getLogger(DwurdySharksMod.class);
   public static final String MODID = "dwurdysharks";
   private static final Collection<Tuple<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

   public DwurdySharksMod(IEventBus modEventBus, ModContainer modContainer) {
      NeoForge.EVENT_BUS.register(this);
      modContainer.registerConfig(ModConfig.Type.SERVER, DwurdySharksConfig.SPEC);
      modEventBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Loading event) -> {
         if (event.getConfig().getSpec() == DwurdySharksConfig.SPEC
            && DwurdySharksConfig.CONFIG_VERSION.get() > DwurdySharksConfig.CURRENT_CONFIG_VERSION) {
            LOGGER.warn("dwurdysharks-server.toml has configVersion {} but this build understands {}; unknown keys are ignored.",
               DwurdySharksConfig.CONFIG_VERSION.get(), DwurdySharksConfig.CURRENT_CONFIG_VERSION);
         }
      });
      modEventBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Reloading event) -> {
         // Fires for a command and for a hand-edited file, the latter on the thread that watches the file.
         MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
         if (event.getConfig().getSpec() == DwurdySharksConfig.SPEC && server != null) {
            server.execute(() -> ConfigAttributeProcedure.applyToLoaded(server));
         }
      });
      SteadyConfig.register(modEventBus);
      DwurdySharksModSounds.REGISTRY.register(modEventBus);
      DwurdySharksModBlocks.REGISTRY.register(modEventBus);
      DwurdySharksModBlockEntities.REGISTRY.register(modEventBus);
      DwurdySharksModItems.REGISTRY.register(modEventBus);
      DwurdySharksModEntities.REGISTRY.register(modEventBus);
      DwurdySharksModTabs.REGISTRY.register(modEventBus);
      DwurdySharksModPotions.REGISTRY.register(modEventBus);
      DwurdySharksModMobEffects.REGISTRY.register(modEventBus);
      DwurdySharksModGameRules.REGISTRY.register(modEventBus);
      DwurdySharksModNumberProviders.REGISTRY.register(modEventBus);
      modEventBus.addListener(this::registerDispenserBehaviors);
   }

   private void registerDispenserBehaviors(FMLCommonSetupEvent event) {
      // Mods set up in parallel and the dispenser registry is a plain map, hence enqueueWork.
      event.enqueueWork(() -> DwurdySharksModItems.REGISTRY.getEntries().forEach(holder -> {
         if (holder.get() instanceof SharkBucketItem bucket) {
            bucket.registerDispenserBehavior();
         }
      }));
   }

   public static void queueServerWork(int tick, Runnable action) {
      if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
         workQueue.add(new Tuple(action, tick));
      }
   }

   /** Queued work holds on to entities, and through them to the whole world, so it must not outlive the server. */
   @SubscribeEvent
   public void onServerStopped(ServerStoppedEvent event) {
      workQueue.clear();
   }

   public static int getPendingServerWork() {
      return workQueue.size();
   }

   @SubscribeEvent
   public void tick(Post event) {
      List<Tuple<Runnable, Integer>> actions = new ArrayList<>();
      workQueue.forEach(work -> {
         work.setB((Integer)work.getB() - 1);
         if ((Integer)work.getB() == 0) {
            actions.add((Tuple<Runnable, Integer>)work);
         }
      });
      workQueue.removeAll(actions);
      actions.forEach(e -> ((Runnable)e.getA()).run());
   }
}
