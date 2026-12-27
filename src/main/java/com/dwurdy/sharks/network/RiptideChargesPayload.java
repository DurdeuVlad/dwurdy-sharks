package com.dwurdy.sharks.network;

import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Tells a player's client how many thresher charges to show. */
public record RiptideChargesPayload(int charges) {
   private static final String VERSION = "1";
   private static SimpleChannel channel;
   /** What the server said last. Only used on the client. */
   private static int shown;

   /** Has to run while the mods are being made; Forge takes no channels later. */
   public static void register() {
      channel = NetworkRegistry.newSimpleChannel(new ResourceLocation("dwurdysharks", "riptide_charges"), () -> VERSION, VERSION::equals, VERSION::equals);
      channel.registerMessage(0, RiptideChargesPayload.class, RiptideChargesPayload::write, RiptideChargesPayload::read, (payload, context) -> {
         context.get().enqueueWork(() -> shown = payload.charges);
         context.get().setPacketHandled(true);
      }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
   }

   private void write(FriendlyByteBuf buffer) {
      buffer.writeVarInt(this.charges);
   }

   private static RiptideChargesPayload read(FriendlyByteBuf buffer) {
      return new RiptideChargesPayload(buffer.readVarInt());
   }

   public static void send(ServerPlayer player, int charges) {
      if (player.connection != null) {
         channel.send(PacketDistributor.PLAYER.with(() -> player), new RiptideChargesPayload(charges));
      }
   }

   public static int shown() {
      return shown;
   }
}
