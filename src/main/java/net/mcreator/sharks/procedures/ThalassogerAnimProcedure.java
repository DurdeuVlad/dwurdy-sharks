package net.mcreator.sharks.procedures;

import net.mcreator.sharks.entity.ThalassogerEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;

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
      if (event.getNewTarget() == null) {
         thalassoger.setTexture("thalassoger");
      } else if (event.getNewTarget() != thalassoger.getTarget()) {
         thalassoger.setTexture("thalassoger_glow");
         level.sendParticles(ParticleTypes.GLOW_SQUID_INK, thalassoger.getX(), thalassoger.getY() + 1.5, thalassoger.getZ(), 8, 0.2, 0.2, 0.2, 0.075);
         level.playSound(null, thalassoger.blockPosition(), SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.HOSTILE, 2.0F, 1.0F);
      }
   }
}
