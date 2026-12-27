package com.dwurdy.sharks.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Tells a player's client how many thresher charges to show. */
@EventBusSubscriber(modid = "dwurdysharks", bus = EventBusSubscriber.Bus.MOD)
public record RiptideChargesPayload(int charges) implements CustomPacketPayload {
   private static final CustomPacketPayload.Type<RiptideChargesPayload> TYPE =
      new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("dwurdysharks", "riptide_charges"));
   private static final StreamCodec<RegistryFriendlyByteBuf, RiptideChargesPayload> CODEC =
      StreamCodec.of((buffer, payload) -> buffer.writeVarInt(payload.charges), buffer -> new RiptideChargesPayload(buffer.readVarInt()));
   /** What the server said last. Only used on the client. */
   private static int shown;

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar("dwurdysharks").playToClient(TYPE, CODEC, (payload, context) -> shown = payload.charges);
   }

   public static void send(ServerPlayer player, int charges) {
      if (player.connection != null && player.connection.hasChannel(TYPE)) {
         PacketDistributor.sendToPlayer(player, new RiptideChargesPayload(charges));
      }
   }

   public static int shown() {
      return shown;
   }

   @Override
   public CustomPacketPayload.Type<RiptideChargesPayload> type() {
      return TYPE;
   }
}
