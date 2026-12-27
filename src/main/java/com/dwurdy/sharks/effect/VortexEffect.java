package com.dwurdy.sharks.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** In the water, items and experience drift towards the bearer. A player also gathers a little experience by themselves. */
public class VortexEffect extends MobEffect {
   private static final double RANGE = 8.0;
   private static final double PULL = 0.05;
   private static final int EXPERIENCE_INTERVAL_TICKS = 20;

   public VortexEffect() {
      super(MobEffectCategory.BENEFICIAL, 0xFF596698);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return true;
   }

   @Override
   public boolean applyEffectTick(LivingEntity bearer, int amplifier) {
      if (!(bearer.level() instanceof ServerLevel level) || !bearer.isInWater()) {
         return true;
      }
      if (bearer instanceof Player && bearer.tickCount % EXPERIENCE_INTERVAL_TICKS == 0) {
         level.addFreshEntity(new ExperienceOrb(level, bearer.getRandomX(3.0), bearer.getY() + 0.5, bearer.getRandomZ(3.0), 1));
      }
      Vec3 centre = bearer.position().add(0.0, 0.5, 0.0);
      for (Entity thing : level.getEntitiesOfClass(Entity.class, bearer.getBoundingBox().inflate(RANGE + amplifier),
         other -> (other instanceof ItemEntity || other instanceof ExperienceOrb) && other.isInWater())) {
         thing.setDeltaMovement(thing.getDeltaMovement().add(centre.subtract(thing.position()).normalize().scale(PULL)));
         thing.hasImpulse = true;
         level.sendParticles(ParticleTypes.NAUTILUS, thing.getX(), thing.getY() + 0.2, thing.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
      }
      return true;
   }
}
