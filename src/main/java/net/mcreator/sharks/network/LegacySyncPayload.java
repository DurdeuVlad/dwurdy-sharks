package net.mcreator.sharks.network;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Up to 1.6.0 servers sent two saved values to every player who joined, and nothing ever used them. This mod no longer
 * sends them, but a player and a server can only connect if both know the channel, so it stays.
 */
@EventBusSubscriber(modid = "dwurdysharks", bus = EventBusSubscriber.Bus.MOD)
public record LegacySyncPayload(int kind, @Nullable CompoundTag data) implements CustomPacketPayload {
   private static final CustomPacketPayload.Type<LegacySyncPayload> TYPE =
      new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("dwurdysharks", "saved_data_sync"));
   private static final StreamCodec<RegistryFriendlyByteBuf, LegacySyncPayload> CODEC = StreamCodec.of((buffer, payload) -> {
      buffer.writeInt(payload.kind);
      buffer.writeNbt(payload.data);
   }, buffer -> new LegacySyncPayload(buffer.readInt(), buffer.readNbt()));

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar("dwurdysharks").playBidirectional(TYPE, CODEC, (payload, context) -> {
      });
   }

   @Override
   public CustomPacketPayload.Type<LegacySyncPayload> type() {
      return TYPE;
   }
}
