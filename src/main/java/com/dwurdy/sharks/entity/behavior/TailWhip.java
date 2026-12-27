package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.entity.OceanAnimal;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/** The thresher shark stuns its prey with its long tail: it stops, swings, and hits up to three victims in front of it. */
public final class TailWhip {
   private static final int DURATION_TICKS = 20;
   private static final int HIT_WITH_TICKS_LEFT = 6;
   private static final int COOLDOWN_TICKS = 100;
   private static final String COOLDOWN_KEY = "dwurdysharks_whip_until";
   private static final double RANGE = 5.0;
   private static final int MAX_VICTIMS = 3;
   private static final float DAMAGE_FACTOR = 2.0F;
   private static final double KNOCKBACK = 2.5;
   /** Cosine of the widest angle from where the shark looks. */
   private static final double IN_FRONT = 0.3;
   private int ticksLeft;

   /** @return whether the shark is swinging its tail right now */
   public <T extends Mob & OceanAnimal> boolean tick(T shark) {
      if (this.ticksLeft > 0) {
         this.ticksLeft--;
         shark.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 10, false, false));
         if (this.ticksLeft == HIT_WITH_TICKS_LEFT) {
            hit(shark);
         }
         return true;
      }
      LivingEntity target = shark.getTarget();
      if (target == null || !target.isAlive() || shark.distanceToSqr(target) > RANGE * RANGE || !EntityCooldown.tryStart(shark, COOLDOWN_KEY, COOLDOWN_TICKS)) {
         return false;
      }
      this.ticksLeft = DURATION_TICKS;
      shark.visuals().playFor("whip", DURATION_TICKS);
      return true;
   }

   private static void hit(Mob shark) {
      Vec3 heading = shark.getViewVector(1.0F);
      float damage = (float)shark.getAttributeValue(Attributes.ATTACK_DAMAGE) * DAMAGE_FACTOR;
      int victims = 0;
      for (LivingEntity victim : shark.level().getEntitiesOfClass(LivingEntity.class, shark.getBoundingBox().inflate(RANGE, 1.0, RANGE),
         other -> other != shark && other.isAlive() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(other) && shark.distanceToSqr(other) <= RANGE * RANGE)) {
         if (victims == MAX_VICTIMS) {
            return;
         }
         if (heading.dot(victim.position().subtract(shark.position()).normalize()) <= IN_FRONT) {
            continue;
         }
         victim.hurt(shark.damageSources().mobAttack(shark), damage);
         victim.knockback(KNOCKBACK, shark.getX() - victim.getX(), shark.getZ() - victim.getZ());
         shark.level().playSound(null, victim.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.0F, 1.0F);
         victims++;
      }
   }
}
