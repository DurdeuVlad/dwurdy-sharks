package net.mcreator.sharks.procedures;

import net.mcreator.sharks.entity.ThalassogerEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;

/** The Thalassoger glows and hums while it has a victim, which is the player's cue to raise a shield. */
@EventBusSubscriber
public final class ThalassogerAnimProcedure {
   private ThalassogerAnimProcedure() {
   }

   @SubscribeEvent
   public static void onEntitySetsAttackTarget(LivingChangeTargetEvent event) {
      if (!(event.getEntity() instanceof ThalassogerEntity thalassoger) || !(thalassoger.level() instanceof ServerLevel level)) {
         return;
      }
      if (event.getNewAboutToBeSetTarget() == null) {
         thalassoger.setTexture("thalassoger");
      } else if (event.getNewAboutToBeSetTarget() != thalassoger.getTarget()) {
         thalassoger.setTexture("thalassoger_glow");
         level.sendParticles(ParticleTypes.GLOW_SQUID_INK, thalassoger.getX(), thalassoger.getY() + 1.5, thalassoger.getZ(), 8, 0.2, 0.2, 0.2, 0.075);
         level.playSound(null, thalassoger.blockPosition(), SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.HOSTILE, 2.0F, 1.0F);
      }
   }
}
