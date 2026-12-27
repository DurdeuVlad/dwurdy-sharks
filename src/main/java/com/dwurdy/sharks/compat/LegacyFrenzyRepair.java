package com.dwurdy.sharks.compat;

import com.dwurdy.sharks.DwurdySharksMod;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;

/**
 * Until 1.5.0 the Frenzy effect raised the base swim speed and knockback resistance and restored them
 * from one value shared by the whole server, so saves can hold wildly wrong values. This puts them
 * back to the entity type's defaults, once per entity.
 */
@EventBusSubscriber
public final class LegacyFrenzyRepair {
   private static final String REPAIRED_KEY = "dwurdysharks_frenzy_repaired";

   private LegacyFrenzyRepair() {
   }

   public static void repairMob(LivingEntity mob) {
      repairOnce(mob, mob.getPersistentData());
   }

   @SubscribeEvent
   public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      Player player = event.getEntity();
      if (!(player.level() instanceof ServerLevel level) || !hadBrokenEffect(level.getServer())) {
         return;
      }
      CompoundTag data = player.getPersistentData();
      CompoundTag persisted = data.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
      repairOnce(player, persisted);
      data.put(Player.PERSISTED_NBT_TAG, persisted);
   }

   /** The old effect kept the values it wanted to restore in a file of its own. */
   private static boolean hadBrokenEffect(MinecraftServer server) {
      OldValues values = server.getDataStorage().get(OldValues.TYPE);
      if (values == null) {
         Path folder = server.getWorldPath(LevelResource.ROOT).resolve("data");
         values = OldValues.read(folder.resolve(DwurdySharksMod.MODID + OldValues.FILE));
         if (!values.used()) {
            values = OldValues.read(folder.resolve(LegacyBensSharksIds.NAMESPACE + OldValues.FILE));
         }
         server.getDataStorage().set(OldValues.TYPE, values);
      }
      return values.used();
   }

   private static final class OldValues extends SavedData {
      private static final Codec<OldValues> CODEC = RecordCodecBuilder.create(instance -> instance.group(
         Codec.DOUBLE.optionalFieldOf("SwimSpeed", 0.0).forGetter(values -> values.swimSpeed),
         Codec.DOUBLE.optionalFieldOf("KBRes", 0.0).forGetter(values -> values.knockbackResistance)
      ).apply(instance, OldValues::new));
      private static final SavedDataType<OldValues> TYPE =
         new SavedDataType<>(Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, "mapvars"), () -> new OldValues(0.0, 0.0), CODEC);
      /** Where Minecraft 1.21.1 kept the file, after the mod id. The world upgrade leaves files of mods where they are. */
      private static final String FILE = "_mapvars.dat";
      private final double swimSpeed;
      private final double knockbackResistance;

      private OldValues(double swimSpeed, double knockbackResistance) {
         this.swimSpeed = swimSpeed;
         this.knockbackResistance = knockbackResistance;
      }

      private boolean used() {
         return this.swimSpeed != 0.0 || this.knockbackResistance != 0.0;
      }

      private static OldValues read(Path file) {
         if (Files.exists(file)) {
            try {
               CompoundTag data = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("data");
               return new OldValues(data.getDoubleOr("SwimSpeed", 0.0), data.getDoubleOr("KBRes", 0.0));
            } catch (IOException e) {
               DwurdySharksMod.LOGGER.error("Could not read {}", file, e);
            }
         }
         return new OldValues(0.0, 0.0);
      }
   }

   private static void repairOnce(LivingEntity entity, CompoundTag marker) {
      if (!marker.getBooleanOr(REPAIRED_KEY, false)) {
         marker.putBoolean(REPAIRED_KEY, true);
         resetBase(entity, NeoForgeMod.SWIM_SPEED);
         resetBase(entity, Attributes.KNOCKBACK_RESISTANCE);
      }
   }

   @SuppressWarnings("unchecked")
   private static void resetBase(LivingEntity entity, Holder<Attribute> attribute) {
      AttributeInstance instance = entity.getAttribute(attribute);
      EntityType<? extends LivingEntity> type = (EntityType<? extends LivingEntity>)entity.getType();
      if (instance == null || !DefaultAttributes.hasSupplier(type)) {
         return;
      }
      AttributeSupplier defaults = DefaultAttributes.getSupplier(type);
      if (defaults.hasAttribute(attribute)) {
         instance.setBaseValue(defaults.getBaseValue(attribute));
      }
   }
}
