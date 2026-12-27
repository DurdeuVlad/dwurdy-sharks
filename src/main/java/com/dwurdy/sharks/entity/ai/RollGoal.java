package com.dwurdy.sharks.entity.ai;

import com.dwurdy.sharks.entity.GreaterAxodileEntity;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.phys.Vec3;

/** The greater axodile rolls straight at its target until it hits someone or something, and is dazed by that. */
public class RollGoal extends Goal {
   private static final double SHORTEST_CHARGE = 4.0;
   private static final double SPEED = 0.8;
   private static final int WINDUP_TICKS = 3;
   private static final int LONGEST_TICKS = 100;
   private static final int COOLDOWN_TICKS = 100;
   private static final int SOUND_INTERVAL_TICKS = 4;
   private static final int SHIELD_WEAR = 40;
   private static final float SHIELD_COOLDOWN_SECONDS = 5.0F;
   private final GreaterAxodileEntity axodile;
   private final BreachGoal breach;
   private Vec3 direction = Vec3.ZERO;
   private int readyAt;
   private int ticks;

   public RollGoal(GreaterAxodileEntity axodile, BreachGoal breach) {
      this.axodile = axodile;
      this.breach = breach;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   @Override
   public boolean canUse() {
      LivingEntity target = this.axodile.getTarget();
      return target != null && target.isAlive() && this.axodile.tickCount >= this.readyAt && this.axodile.onGround() && !this.axodile.isInWater()
         && !this.axodile.isDazed() && !this.axodile.closerThan(target, SHORTEST_CHARGE) && DwurdySharksConfig.GREATER_AXODILES_ROLL.get();
   }

   @Override
   public boolean canContinueToUse() {
      return !this.axodile.isDazed() && !this.axodile.isInWater() && this.ticks < LONGEST_TICKS + WINDUP_TICKS;
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   @Override
   public void start() {
      this.ticks = 0;
      this.axodile.getNavigation().stop();
      this.axodile.setRolling(true);
      Vec3 way = this.axodile.getTarget().position().subtract(this.axodile.position()).multiply(1.0, 0.0, 1.0);
      // Right above or below there is no direction to roll in.
      this.direction = way.lengthSqr() < 1.0E-4 ? this.axodile.getForward().multiply(1.0, 0.0, 1.0).normalize() : way.normalize();
   }

   @Override
   public void stop() {
      this.axodile.setRolling(false);
      this.readyAt = this.axodile.tickCount + COOLDOWN_TICKS;
      if (this.axodile.isInWater()) {
         this.breach.delayAfterRoll();
      }
   }

   @Override
   public void tick() {
      if (this.ticks++ < WINDUP_TICKS) {
         return;
      }
      Vec3 position = this.axodile.position();
      this.axodile.setDeltaMovement(this.direction.x * SPEED, this.axodile.getDeltaMovement().y, this.direction.z * SPEED);
      Leap.faceMotion(this.axodile);
      for (int ahead = 1; ahead <= 3; ahead++) {
         this.axodile.breakIceAround(BlockPos.containing(position.add(this.direction.scale(ahead)).add(0.0, 0.5, 0.0)));
      }
      if (this.ticks % SOUND_INTERVAL_TICKS == 0) {
         this.axodile.playSound(SoundEvents.DEEPSLATE_STEP, 2.5F, 0.1F);
      }
      if (this.axodile.horizontalCollision) {
         this.axodile.daze();
         return;
      }
      if (!(this.axodile.level() instanceof ServerLevel level)) {
         return;
      }
      for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, this.axodile.getBoundingBox().inflate(0.5),
         other -> other != this.axodile && other.isAlive() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(other))) {
         this.runOver(level, victim);
         this.axodile.daze();
         return;
      }
   }

   private void runOver(ServerLevel level, LivingEntity victim) {
      if (victim instanceof Player player && player.isBlocking()) {
         ItemStack shield = player.getItemBlockingWith();
         BlocksAttacks blocking = shield == null ? null : shield.get(DataComponents.BLOCKS_ATTACKS);
         if (blocking != null) {
            shield.hurtAndBreak(SHIELD_WEAR, player, player.getUsedItemHand());
            blocking.disable(level, player, SHIELD_COOLDOWN_SECONDS, shield);
         }
         this.axodile.playSound(SoundEvents.SHIELD_BREAK.value(), 1.0F, 1.0F);
      } else {
         this.axodile.swing(InteractionHand.MAIN_HAND);
         this.axodile.doHurtTarget(level, victim);
      }
      Vec3 push = victim.position().subtract(this.axodile.position()).multiply(1.0, 0.0, 1.0);
      push = push.lengthSqr() < 1.0E-4 ? this.direction : push.normalize();
      victim.setDeltaMovement(push.x * 1.5, 0.4, push.z * 1.5);
      victim.hurtMarked = true;
      ((ServerLevel)this.axodile.level()).sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY(0.5), victim.getZ(), 15, 0.5, 0.5, 0.5, 0.1);
   }
}
