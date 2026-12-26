package net.mcreator.sharks.procedures;

import javax.annotation.Nullable;
import net.mcreator.sharks.entity.CookiecutterSharkEntity;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

@EventBusSubscriber
public class CookieGlobalProcedure {
   @SubscribeEvent
   public static void onEntityAttacked(LivingAttackEvent event) {
      if (event.getEntity() != null) {
         execute(event, event.getEntity(), event.getSource().getEntity());
      }
   }

   public static void execute(Entity entity, Entity sourceentity) {
      execute(null, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null && DwurdySharksConfig.PARASITE_ENABLED.get()) {
         if (entity instanceof LivingEntity
            && !(entity instanceof CookiecutterSharkEntity)
            && !(entity instanceof LivingEntity _livEnt2 && _livEnt2.hasEffect(DwurdySharksModMobEffects.PARASITE.get()))
            && sourceentity instanceof CookiecutterSharkEntity
            && !(
               entity instanceof LivingEntity _livEnt4
                  && _livEnt4.hasEffect(DwurdySharksModMobEffects.PARASITE.get())
                  && entity instanceof LivingEntity _livEnt5
                  && _livEnt5.hasEffect(DwurdySharksModMobEffects.SEALING.get())
            )) {
            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.PARASITE.get(),
                  DwurdySharksConfig.ticks(DwurdySharksConfig.PARASITE_ATTACHED_SECONDS), 0, true, false));
            }

            if (!sourceentity.level().isClientSide()) {
               sourceentity.discard();
            }
         }
      }
   }
}
