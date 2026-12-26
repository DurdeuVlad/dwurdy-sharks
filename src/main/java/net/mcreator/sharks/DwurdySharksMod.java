package net.mcreator.sharks;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModBiomeModifiers;
import net.mcreator.sharks.init.DwurdySharksModBlockEntities;
import net.mcreator.sharks.init.DwurdySharksModBlocks;
import net.mcreator.sharks.init.DwurdySharksModEnchantments;
import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.mcreator.sharks.init.DwurdySharksModGameRules;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.item.SharkBucketItem;
import net.mcreator.sharks.init.DwurdySharksModLootModifiers;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.mcreator.sharks.init.DwurdySharksModPotions;
import net.mcreator.sharks.init.DwurdySharksModSounds;
import net.mcreator.sharks.init.DwurdySharksModTabs;
import net.mcreator.sharks.procedures.ConfigAttributeProcedure;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Tuple;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("dwurdysharks")
public class DwurdySharksMod {
   public static final Logger LOGGER = LogManager.getLogger(DwurdySharksMod.class);
   public static final String MODID = "dwurdysharks";
   private static final String PROTOCOL_VERSION = "1";
   public static final SimpleChannel PACKET_HANDLER = NetworkRegistry.newSimpleChannel(
      new ResourceLocation(MODID, MODID), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals
   );
   private static int messageID = 0;
   private static final Collection<Tuple<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

   public DwurdySharksMod() {
      MinecraftForge.EVENT_BUS.register(this);
      IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
      ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, DwurdySharksConfig.SPEC);
      modEventBus.addListener((ModConfigEvent.Loading event) -> {
         if (event.getConfig().getSpec() == DwurdySharksConfig.SPEC
            && DwurdySharksConfig.CONFIG_VERSION.get() > DwurdySharksConfig.CURRENT_CONFIG_VERSION) {
            LOGGER.warn("dwurdysharks-server.toml has configVersion {} but this build understands {}; unknown keys are ignored.",
               DwurdySharksConfig.CONFIG_VERSION.get(), DwurdySharksConfig.CURRENT_CONFIG_VERSION);
         }
      });
      modEventBus.addListener((net.minecraftforge.fml.event.config.ModConfigEvent.Reloading event) -> {
         // Fires for a command and for a hand-edited file, the latter on the thread that watches the file.
         MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
         if (event.getConfig().getSpec() == DwurdySharksConfig.SPEC && server != null) {
            server.execute(() -> ConfigAttributeProcedure.applyToLoaded(server));
         }
      });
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
      DwurdySharksModGameRules.register();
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

   public static <T> void addNetworkMessage(
      Class<T> messageType,
      BiConsumer<T, FriendlyByteBuf> encoder,
      Function<FriendlyByteBuf, T> decoder,
      BiConsumer<T, Supplier<NetworkEvent.Context>> messageConsumer
   ) {
      PACKET_HANDLER.registerMessage(messageID, messageType, encoder, decoder, messageConsumer);
      messageID++;
   }

   public static void queueServerWork(int tick, Runnable action) {
      if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
         workQueue.add(new Tuple<>(action, tick));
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
   public void tick(TickEvent.ServerTickEvent event) {
      if (event.phase == TickEvent.Phase.END) {
         List<Tuple<Runnable, Integer>> actions = new ArrayList<>();
         workQueue.forEach(work -> {
            work.setB(work.getB() - 1);
            if (work.getB() == 0) {
               actions.add(work);
            }
         });
         workQueue.removeAll(actions);
         actions.forEach(e -> e.getA().run());
      }
   }
}
