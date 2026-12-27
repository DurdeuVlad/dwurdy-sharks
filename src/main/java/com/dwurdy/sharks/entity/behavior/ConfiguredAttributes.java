package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.compat.LegacyFrenzyRepair;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber
public final class ConfiguredAttributes {
   private static final ResourceLocation SPEED_MODIFIER_ID =
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "config_speed");
   private static final ResourceLocation HEALTH_MODIFIER_ID =
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "config_health");
   private static final ResourceLocation AGGRO_RANGE_MODIFIER_ID =
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "config_aggro_range");

   private ConfiguredAttributes() {
   }

   @SubscribeEvent
   public static void onEntityJoin(EntityJoinLevelEvent event) {
      if (event.getLevel().isClientSide()
         || !(event.getEntity() instanceof LivingEntity living)
         || !DwurdySharksConfig.isModEntity(living.getType())) {
         return;
      }
      if (event.loadedFromDisk()) {
         LegacyFrenzyRepair.repairMob(living);
      }
      apply(living);
   }

   /** Brings the animals that are already in the world in line with the config. */
   public static void applyToLoaded(MinecraftServer server) {
      for (ServerLevel level : server.getAllLevels()) {
         for (Entity entity : level.getAllEntities()) {
            if (entity instanceof LivingEntity living && DwurdySharksConfig.isModEntity(living.getType())) {
               apply(living);
            }
         }
      }
   }

   private static void apply(LivingEntity living) {
      BensSharksStats.apply(living);
      applySpeed(living);
      applyHealth(living);
      applyAggroRange(living);
   }

   private static void applySpeed(LivingEntity living) {
      AttributeInstance speed = living.getAttribute(Attributes.MOVEMENT_SPEED);
      if (speed == null) {
         return;
      }
      double multiplier = DwurdySharksConfig.speedMultiplier(living.getType());
      if (multiplier == 1.0) {
         speed.removeModifier(SPEED_MODIFIER_ID);
      } else {
         speed.addOrUpdateTransientModifier(
            new AttributeModifier(SPEED_MODIFIER_ID, multiplier - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      }
   }

   private static void applyHealth(LivingEntity living) {
      AttributeInstance health = living.getAttribute(Attributes.MAX_HEALTH);
      if (health == null) {
         return;
      }
      double override = DwurdySharksConfig.healthOverride(living.getType());
      double wanted = override <= 0.0 ? 0.0 : override - health.getBaseValue();
      AttributeModifier present = health.getModifier(HEALTH_MODIFIER_ID);
      if ((present == null ? 0.0 : present.amount()) == wanted) {
         return;
      }
      float before = living.getMaxHealth();
      // Saved with the animal: without it the game would cut its health down to the normal maximum on every load.
      health.removeModifier(HEALTH_MODIFIER_ID);
      if (wanted != 0.0) {
         health.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER_ID, wanted, AttributeModifier.Operation.ADD_VALUE));
      }
      if (living.isAlive() && before > 0.0F) {
         // A healthy animal stays healthy and a hurt one stays as hurt as it was.
         living.setHealth(living.getHealth() / before * living.getMaxHealth());
      }
   }

   private static void applyAggroRange(LivingEntity living) {
      AttributeInstance range = living.getAttribute(Attributes.FOLLOW_RANGE);
      if (range == null) {
         return;
      }
      double multiplier = DwurdySharksConfig.AGGRO_FOLLOW_RANGE_MULTIPLIER.get();
      if (multiplier == 1.0) {
         range.removeModifier(AGGRO_RANGE_MODIFIER_ID);
      } else {
         range.addOrUpdateTransientModifier(
            new AttributeModifier(AGGRO_RANGE_MODIFIER_ID, multiplier - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      }
   }
}
