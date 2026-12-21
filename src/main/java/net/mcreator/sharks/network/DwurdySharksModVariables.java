package net.mcreator.sharks.network;

import java.util.function.Supplier;
import net.mcreator.sharks.DwurdySharksMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

@EventBusSubscriber(
   bus = Bus.MOD
)
public class DwurdySharksModVariables {
   @SubscribeEvent
   public static void init(FMLCommonSetupEvent event) {
      DwurdySharksMod.addNetworkMessage(
         DwurdySharksModVariables.SavedDataSyncMessage.class,
         DwurdySharksModVariables.SavedDataSyncMessage::buffer,
         DwurdySharksModVariables.SavedDataSyncMessage::new,
         DwurdySharksModVariables.SavedDataSyncMessage::handler
      );
   }

   @EventBusSubscriber
   public static class EventBusVariableHandlers {
      @SubscribeEvent
      public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
         if (event.getEntity() instanceof ServerPlayer player) {
            SavedData mapdata = DwurdySharksModVariables.MapVariables.get(event.getEntity().level());
            SavedData worlddata = DwurdySharksModVariables.WorldVariables.get(event.getEntity().level());
            if (mapdata != null) {
               DwurdySharksMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), new DwurdySharksModVariables.SavedDataSyncMessage(0, mapdata));
            }

            if (worlddata != null) {
               DwurdySharksMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), new DwurdySharksModVariables.SavedDataSyncMessage(1, worlddata));
            }
         }
      }

      @SubscribeEvent
      public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
         if (event.getEntity() instanceof ServerPlayer player) {
            SavedData worlddata = DwurdySharksModVariables.WorldVariables.get(event.getEntity().level());
            if (worlddata != null) {
               DwurdySharksMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), new DwurdySharksModVariables.SavedDataSyncMessage(1, worlddata));
            }
         }
      }
   }

   public static class MapVariables extends SavedData {
      public static final String DATA_NAME = "dwurdysharks_mapvars";
      public double SwimSpeed = 0.0;
      public double KBRes = 0.0;
      public boolean Sitting = false;
      static DwurdySharksModVariables.MapVariables clientSide = new DwurdySharksModVariables.MapVariables();

      public static DwurdySharksModVariables.MapVariables load(CompoundTag tag) {
         DwurdySharksModVariables.MapVariables data = new DwurdySharksModVariables.MapVariables();
         data.read(tag);
         return data;
      }

      public void read(CompoundTag nbt) {
         this.SwimSpeed = nbt.getDouble("SwimSpeed");
         this.KBRes = nbt.getDouble("KBRes");
         this.Sitting = nbt.getBoolean("Sitting");
      }

      @Override
      public CompoundTag save(CompoundTag nbt) {
         nbt.putDouble("SwimSpeed", this.SwimSpeed);
         nbt.putDouble("KBRes", this.KBRes);
         nbt.putBoolean("Sitting", this.Sitting);
         return nbt;
      }

      public void syncData(LevelAccessor world) {
         this.setDirty();
         if (world instanceof Level && !world.isClientSide()) {
            DwurdySharksMod.PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), new DwurdySharksModVariables.SavedDataSyncMessage(0, this));
         }
      }

      public static DwurdySharksModVariables.MapVariables get(LevelAccessor world) {
         return world instanceof ServerLevelAccessor serverLevelAcc
            ? serverLevelAcc.getLevel()
               .getServer()
               .getLevel(Level.OVERWORLD)
               .getDataStorage()
               .computeIfAbsent(DwurdySharksModVariables.MapVariables::load, DwurdySharksModVariables.MapVariables::new, DATA_NAME)
            : clientSide;
      }
   }

   public static class SavedDataSyncMessage {
      private final int type;
      private SavedData data;

      public SavedDataSyncMessage(FriendlyByteBuf buffer) {
         this.type = buffer.readInt();
         CompoundTag nbt = buffer.readNbt();
         if (nbt != null) {
            this.data = this.type == 0 ? new DwurdySharksModVariables.MapVariables() : new DwurdySharksModVariables.WorldVariables();
            if (this.data instanceof DwurdySharksModVariables.MapVariables mapVariables) {
               mapVariables.read(nbt);
            } else if (this.data instanceof DwurdySharksModVariables.WorldVariables worldVariables) {
               worldVariables.read(nbt);
            }
         }
      }

      public SavedDataSyncMessage(int type, SavedData data) {
         this.type = type;
         this.data = data;
      }

      public static void buffer(DwurdySharksModVariables.SavedDataSyncMessage message, FriendlyByteBuf buffer) {
         buffer.writeInt(message.type);
         if (message.data != null) {
            buffer.writeNbt(message.data.save(new CompoundTag()));
         }
      }

      public static void handler(DwurdySharksModVariables.SavedDataSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
         NetworkEvent.Context context = contextSupplier.get();
         context.enqueueWork(() -> {
            if (!context.getDirection().getReceptionSide().isServer() && message.data != null) {
               if (message.type == 0) {
                  DwurdySharksModVariables.MapVariables.clientSide.read(message.data.save(new CompoundTag()));
               } else {
                  DwurdySharksModVariables.WorldVariables.clientSide.read(message.data.save(new CompoundTag()));
               }
            }
         });
         context.setPacketHandled(true);
      }
   }

   public static class WorldVariables extends SavedData {
      public static final String DATA_NAME = "dwurdysharks_worldvars";
      public BlockState REMORABUCKETPLAYERRIGHTCLICKEDONENTITY = Blocks.AIR.defaultBlockState();
      static DwurdySharksModVariables.WorldVariables clientSide = new DwurdySharksModVariables.WorldVariables();

      public static DwurdySharksModVariables.WorldVariables load(CompoundTag tag) {
         DwurdySharksModVariables.WorldVariables data = new DwurdySharksModVariables.WorldVariables();
         data.read(tag);
         return data;
      }

      public void read(CompoundTag nbt) {
         this.REMORABUCKETPLAYERRIGHTCLICKEDONENTITY = NbtUtils.readBlockState(
            BuiltInRegistries.BLOCK.asLookup(), nbt.getCompound("REMORABUCKETPLAYERRIGHTCLICKEDONENTITY")
         );
      }

      @Override
      public CompoundTag save(CompoundTag nbt) {
         nbt.put("REMORABUCKETPLAYERRIGHTCLICKEDONENTITY", NbtUtils.writeBlockState(this.REMORABUCKETPLAYERRIGHTCLICKEDONENTITY));
         return nbt;
      }

      public void syncData(LevelAccessor world) {
         this.setDirty();
         if (world instanceof ServerLevel level) {
            DwurdySharksMod.PACKET_HANDLER.send(PacketDistributor.DIMENSION.with(level::dimension), new DwurdySharksModVariables.SavedDataSyncMessage(1, this));
         }
      }

      public static DwurdySharksModVariables.WorldVariables get(LevelAccessor world) {
         return world instanceof ServerLevel level
            ? level.getDataStorage()
               .computeIfAbsent(DwurdySharksModVariables.WorldVariables::load, DwurdySharksModVariables.WorldVariables::new, DATA_NAME)
            : clientSide;
      }
   }
}
