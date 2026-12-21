package net.mcreator.sharks.procedures;

import net.mcreator.sharks.init.DwurdySharksConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;

@EventBusSubscriber
public final class SharkDespawnProcedure {
   private static final int CHECK_INTERVAL_TICKS = 40;

   private SharkDespawnProcedure() {
   }

   @SubscribeEvent
   public static void onEntityTick(LivingTickEvent event) {
      if (event.getEntity().level().isClientSide()
         || !(event.getEntity() instanceof Mob mob)
         || (mob.tickCount + mob.getId()) % CHECK_INTERVAL_TICKS != 0
         || !isDespawnEligible(mob)) {
         return;
      }
      checkHardDespawn(mob);
   }

   public static boolean isDespawnEligible(Mob mob) {
      return DwurdySharksConfig.isModEntity(mob.getType())
         && !mob.isPersistenceRequired()
         && !mob.hasCustomName()
         && !(mob instanceof TamableAnimal tamable && tamable.isTame());
   }

   public static void checkHardDespawn(Mob mob) {
      int distance = DwurdySharksConfig.HARD_DESPAWN_DISTANCE_BLOCKS.get();
      if (distance <= 0 || mob.level().getNearestPlayer(mob, -1.0) == null) {
         return;
      }
      if (mob.level().getNearestPlayer(mob, distance) == null) {
         mob.discard();
      }
   }
}
