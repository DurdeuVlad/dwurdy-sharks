package com.dwurdy.sharks.entity.ai;

import com.dwurdy.sharks.entity.AngelsharkEntity;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** A hungry angelshark buries itself in the seabed and leaps at the first prey that comes close. */
public class AngelsharkHideGoal extends Goal {
   private static final int ONE_IN = 25;
   private static final int MIN_HIDE_TICKS = 200;
   private static final int SEARCH_DISTANCE = 8;
   private static final int GIVE_UP_TICKS = 200;
   private static final int LUNGE_TICKS = 15;
   private static final double AMBUSH_RANGE = 3.0;
   private static final double LUNGE_SPEED = 0.8;
   private static final float LUNGE_DAMAGE = 6.0F;
   private static final Vec3 SINK = new Vec3(0.0, -0.05, 0.0);
   private final AngelsharkEntity shark;
   private int ticksLeft;
   private boolean buried;
   private boolean lunging;
   @Nullable
   private BlockPos spot;
   private boolean done;

   public AngelsharkHideGoal(AngelsharkEntity shark) {
      this.shark = shark;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
   }

   @Override
   public boolean canUse() {
      if (!this.shark.isHungry() || !this.shark.isReadyToAmbush() || this.shark.isDigging() || !this.shark.isInWater()
         || this.shark.getRandom().nextInt(ONE_IN) != 0) {
         return false;
      }
      this.spot = Seabed.findNear(this.shark, SEARCH_DISTANCE);
      if (this.spot == null) {
         // The search is not free, so over bare rock it waits a while before it looks again.
         this.shark.restFromAmbush();
      }
      return this.spot != null;
   }

   @Override
   public boolean canContinueToUse() {
      return !this.done && this.ticksLeft > 0 && !this.shark.isDigging() && this.shark.isInWater();
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   @Override
   public void start() {
      this.ticksLeft = GIVE_UP_TICKS;
      this.buried = false;
      this.lunging = false;
      this.done = false;
      this.shark.getNavigation().moveTo(this.spot.getX() + 0.5, this.spot.getY() + 1.0, this.spot.getZ() + 0.5, 1.0);
   }

   private void bury() {
      this.buried = true;
      this.ticksLeft = MIN_HIDE_TICKS + this.shark.getRandom().nextInt(MIN_HIDE_TICKS);
      this.shark.getNavigation().stop();
      this.shark.setDeltaMovement(SINK);
      Seabed.stirUp(this.shark, 20);
      this.shark.setHidden(true);
      this.shark.playSound(SoundEvents.SAND_BREAK, 1.0F, 1.0F);
   }

   @Override
   public void stop() {
      this.shark.setHidden(false);
      this.shark.restFromAmbush();
      this.shark.setTarget(null);
   }

   @Override
   public void tick() {
      this.ticksLeft--;
      if (!this.buried) {
         if (Seabed.under(this.shark) != null) {
            this.bury();
         } else if (this.shark.getNavigation().isDone()) {
            this.done = true;
         }
         return;
      }
      LivingEntity prey = this.shark.getTarget();
      if (!this.lunging) {
         this.shark.setDeltaMovement(SINK);
         if (prey != null && prey.isAlive() && this.shark.closerThan(prey, AMBUSH_RANGE)) {
            this.lungeAt(prey);
         }
      } else if (prey != null && prey.isAlive() && this.shark.getBoundingBox().inflate(0.5).intersects(prey.getBoundingBox())) {
         this.shark.swing(InteractionHand.MAIN_HAND, true);
         prey.hurt(this.shark.damageSources().mobAttack(this.shark), LUNGE_DAMAGE + (float)this.shark.getAttributeValue(Attributes.ATTACK_DAMAGE));
         this.done = true;
      }
   }

   private void lungeAt(LivingEntity prey) {
      this.lunging = true;
      this.ticksLeft = LUNGE_TICKS;
      this.shark.setHidden(false);
      this.shark.lookAt(prey, 100.0F, 100.0F);
      this.shark.setDeltaMovement(prey.position().subtract(this.shark.position()).normalize().scale(LUNGE_SPEED).add(0.0, 0.1, 0.0));
      this.shark.hasImpulse = true;
      this.shark.playSound(SoundEvents.SAND_BREAK, 1.0F, 1.0F);
      Seabed.stirUp(this.shark, 20);
   }
}
