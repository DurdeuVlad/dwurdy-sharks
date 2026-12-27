package com.dwurdy.sharks.compat;

import com.dwurdy.sharks.DwurdySharksMod;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;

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
      CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
      repairOnce(player, persisted);
      data.put(Player.PERSISTED_NBT_TAG, persisted);
   }

   /** The old effect kept the values it wanted to restore in the overworld's data folder. The files are only read, never changed. */
   private static boolean hadBrokenEffect(MinecraftServer server) {
      return Stream.of(DwurdySharksMod.MODID, LegacyBensSharksIds.NAMESPACE)
         .map(mod -> server.overworld().getDataStorage().get(OldValues::new, mod + "_mapvars"))
         .anyMatch(values -> values != null && values.used);
   }

   private static final class OldValues extends SavedData {
      private final boolean used;

      private OldValues(CompoundTag tag) {
         this.used = tag.getDouble("SwimSpeed") != 0.0 || tag.getDouble("KBRes") != 0.0;
      }

      @Override
      public CompoundTag save(CompoundTag tag) {
         return tag;
      }
   }

   private static void repairOnce(LivingEntity entity, CompoundTag marker) {
      if (!marker.getBoolean(REPAIRED_KEY)) {
         marker.putBoolean(REPAIRED_KEY, true);
         resetBase(entity, ForgeMod.SWIM_SPEED.get());
         resetBase(entity, Attributes.KNOCKBACK_RESISTANCE);
      }
   }

   @SuppressWarnings("unchecked")
   private static void resetBase(LivingEntity entity, Attribute attribute) {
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
