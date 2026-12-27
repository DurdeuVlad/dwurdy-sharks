package com.dwurdy.sharks.network;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Up to 1.6.1 servers sent two saved values to every player who joined, and nothing ever used them. This mod no longer
 * sends them, but a player and a server can only connect if both know the channel, so it stays.
 */
public record LegacySyncMessage(int kind, @Nullable CompoundTag data) {
   private static final String VERSION = "1";

   /** Has to run while the mods are being made; Forge takes no channels later. */
   public static void register() {
      SimpleChannel channel = NetworkRegistry.newSimpleChannel(new ResourceLocation("dwurdysharks", "dwurdysharks"), () -> VERSION, VERSION::equals, VERSION::equals);
      channel.registerMessage(0, LegacySyncMessage.class, LegacySyncMessage::write, LegacySyncMessage::read,
         (message, context) -> context.get().setPacketHandled(true));
   }

   private void write(FriendlyByteBuf buffer) {
      buffer.writeInt(this.kind);
      buffer.writeNbt(this.data);
   }

   private static LegacySyncMessage read(FriendlyByteBuf buffer) {
      return new LegacySyncMessage(buffer.readInt(), buffer.readNbt());
   }
}
