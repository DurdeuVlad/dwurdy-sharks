package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksConfig;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber
public final class ConfigAttributeProcedure {
   private static final UUID SPEED_MODIFIER_ID =
      UUID.nameUUIDFromBytes("dwurdysharks:config_speed".getBytes(StandardCharsets.UTF_8));
   private static final UUID HEALTH_MODIFIER_ID =
      UUID.nameUUIDFromBytes("dwurdysharks:config_health".getBytes(StandardCharsets.UTF_8));
   private static final UUID AGGRO_RANGE_MODIFIER_ID =
      UUID.nameUUIDFromBytes("dwurdysharks:config_aggro_range".getBytes(StandardCharsets.UTF_8));

   private ConfigAttributeProcedure() {
   }

   @SubscribeEvent
   public static void onEntityJoin(EntityJoinLevelEvent event) {
      if (event.getLevel().isClientSide()
         || !(event.getEntity() instanceof LivingEntity living)
         || !DwurdySharksConfig.isModEntity(living.getType())) {
         return;
      }
      if (event.loadedFromDisk()) {
         LegacyFrenzyRepairProcedure.repairMob(living);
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

   // 1.21.1 AttributeInstance.addOrUpdateTransientModifier; on 1.20.1 adding a UUID twice throws.
   private static void addOrUpdate(AttributeInstance instance, AttributeModifier modifier) {
      instance.removeModifier(modifier.getId());
      instance.addTransientModifier(modifier);
   }
}
