package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.compat.LegacyFrenzyRepair;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber
public final class ConfiguredAttributes {
   private static final UUID SPEED_MODIFIER_ID = modifierId("config_speed");
   private static final UUID HEALTH_MODIFIER_ID = modifierId("config_health");
   private static final UUID AGGRO_RANGE_MODIFIER_ID = modifierId("config_aggro_range");

   private ConfiguredAttributes() {
   }

   /** The health modifier is saved with the animal, so its id must stay the same. */
   private static UUID modifierId(String name) {
      return UUID.nameUUIDFromBytes(("dwurdysharks:" + name).getBytes(StandardCharsets.UTF_8));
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
         addOrUpdate(speed,
            new AttributeModifier(SPEED_MODIFIER_ID, "dwurdysharks:config_speed", multiplier - 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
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
      if ((present == null ? 0.0 : present.getAmount()) == wanted) {
         return;
      }
      float before = living.getMaxHealth();
      // Saved with the animal: without it the game would cut its health down to the normal maximum on every load.
      health.removeModifier(HEALTH_MODIFIER_ID);
      if (wanted != 0.0) {
         health.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER_ID, "dwurdysharks:config_health", wanted, AttributeModifier.Operation.ADDITION));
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
         addOrUpdate(range,
            new AttributeModifier(AGGRO_RANGE_MODIFIER_ID, "dwurdysharks:config_aggro_range", multiplier - 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
      }
   }

   /** Adding a modifier that is already there is an error. */
   private static void addOrUpdate(AttributeInstance attribute, AttributeModifier modifier) {
      attribute.removeModifier(modifier.getId());
      attribute.addTransientModifier(modifier);
   }
}
