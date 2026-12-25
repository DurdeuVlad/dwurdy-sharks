package net.mcreator.sharks.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.mcreator.sharks.DwurdySharksMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

/** World-wide values left behind by old versions of the mod; only the repair of the old Frenzy effect reads them. */
public final class DwurdySharksModVariables {
   private DwurdySharksModVariables() {
   }

   public static class MapVariables extends SavedData {
      private static final Codec<MapVariables> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.DOUBLE.optionalFieldOf("SwimSpeed", 0.0).forGetter(data -> data.SwimSpeed),
               Codec.DOUBLE.optionalFieldOf("KBRes", 0.0).forGetter(data -> data.KBRes)
            )
            .apply(instance, MapVariables::new)
      );
      private static final SavedDataType<MapVariables> TYPE = new SavedDataType<>(
         Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, "mapvars"), MapVariables::new, CODEC
      );
      /** Where Minecraft 1.21.1 kept the file. The world upgrade leaves files of mods where they are. */
      private static final String OLD_FILE = "dwurdysharks_mapvars.dat";
      public final double SwimSpeed;
      public final double KBRes;

      public MapVariables() {
         this(0.0, 0.0);
      }

      private MapVariables(double swimSpeed, double kbRes) {
         this.SwimSpeed = swimSpeed;
         this.KBRes = kbRes;
      }

      public static MapVariables get(MinecraftServer server) {
         MapVariables data = server.getDataStorage().get(TYPE);
         if (data == null) {
            data = readOldFile(server.getWorldPath(LevelResource.ROOT).resolve("data").resolve(OLD_FILE));
            server.getDataStorage().set(TYPE, data);
         }
         return data;
      }

      private static MapVariables readOldFile(Path file) {
         if (Files.exists(file)) {
            try {
               CompoundTag data = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("data");
               return new MapVariables(data.getDoubleOr("SwimSpeed", 0.0), data.getDoubleOr("KBRes", 0.0));
            } catch (IOException e) {
               DwurdySharksMod.LOGGER.error("Could not read {}", file, e);
            }
         }
         return new MapVariables();
      }
   }
}
