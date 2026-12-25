package net.mcreator.sharks.procedures;

import net.mcreator.sharks.network.DwurdySharksModVariables;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.player.Player;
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
public final class LegacyFrenzyRepairProcedure {
   private static final String REPAIRED_KEY = "dwurdysharks_frenzy_repaired";

   /** The effect's modifier on 1.20.1. The world upgrade turns it into this id, which ending the effect no longer removes. */
   private static final Identifier OLD_KNOCKBACK_MODIFIER = Identifier.withDefaultNamespace("5d0e6c1a-7b0c-4f0b-9a43-0f7c5b1de202");

   private LegacyFrenzyRepairProcedure() {
   }

   public static void repairMob(LivingEntity mob) {
      removeOldModifier(mob);
      repairOnce(mob, mob.getPersistentData());
   }

   @SubscribeEvent
   public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      Player player = event.getEntity();
      removeOldModifier(player);
      DwurdySharksModVariables.MapVariables legacy = DwurdySharksModVariables.MapVariables.get(player.level().getServer());
      // Both are zero unless this world ran a version with the broken effect.
      if (legacy.SwimSpeed == 0.0 && legacy.KBRes == 0.0) {
         return;
      }
      CompoundTag data = player.getPersistentData();
      CompoundTag persisted = data.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
      repairOnce(player, persisted);
      data.put(Player.PERSISTED_NBT_TAG, persisted);
   }

   private static void removeOldModifier(LivingEntity entity) {
      AttributeInstance knockback = entity.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
      if (knockback != null) {
         knockback.removeModifier(OLD_KNOCKBACK_MODIFIER);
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
