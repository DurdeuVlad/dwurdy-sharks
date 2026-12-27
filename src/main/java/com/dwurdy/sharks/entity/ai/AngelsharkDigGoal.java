package com.dwurdy.sharks.entity.ai;

import com.dwurdy.sharks.entity.AngelsharkEntity;
import com.dwurdy.sharks.entity.AnimalVisuals;
import com.dwurdy.sharks.entity.behavior.SharkLoot;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.goal.Goal;

/** A fed angelshark swims to the nearest sand or gravel and digs up something that was lost there. */
public class AngelsharkDigGoal extends Goal {
   private static final int DIG_TICKS = 100;
   private static final int GIVE_UP_TICKS = 900;
   private static final int REPATH_TICKS = 20;
   private static final int SOUND_INTERVAL_TICKS = 5;
   private static final double SPEED = 1.2;
   private final AngelsharkEntity shark;
   @Nullable
   private BlockPos spot;
   private int ticks;
   private int dugTicks;

   public AngelsharkDigGoal(AngelsharkEntity shark) {
      this.shark = shark;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
   }

   @Override
   public boolean canUse() {
      return this.shark.isDigging() && this.shark.isInWater();
   }

   @Override
   public boolean canContinueToUse() {
      return this.shark.isDigging() && this.ticks < GIVE_UP_TICKS;
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   @Override
   public void start() {
      this.ticks = 0;
      this.dugTicks = 0;
      this.spot = Seabed.findNear(this.shark);
      this.shark.setAnimation("sprint");
      this.shark.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY.get(), 400, 1, true, false));
   }

   @Override
   public void stop() {
      this.shark.setDigging(false);
      this.shark.setAnimation(AnimalVisuals.REST);
      this.shark.removeEffect(DwurdySharksModMobEffects.FRENZY.get());
      this.shark.getNavigation().stop();
   }

   @Override
   public void tick() {
      this.ticks++;
      if (this.dugTicks == 0 && !this.hasArrived()) {
         this.swimThere();
         return;
      }
      if (this.dugTicks++ == 0) {
         this.shark.getNavigation().stop();
         this.shark.setAnimation(AnimalVisuals.REST);
         this.shark.removeEffect(DwurdySharksModMobEffects.FRENZY.get());
      }
      this.shark.setDeltaMovement(0.0, -0.05, 0.0);
      Seabed.stirUp(this.shark, 5);
      if (this.dugTicks % SOUND_INTERVAL_TICKS == 0) {
         this.shark.playSound(SoundEvents.BRUSH_SAND, 1.0F, 1.0F);
      }
      if (this.dugTicks >= DIG_TICKS && this.shark.level() instanceof ServerLevel level) {
         SharkLoot.dropDugUp(level, this.shark);
         this.shark.setDigging(false);
      }
   }

   private boolean hasArrived() {
      return this.spot != null && Seabed.under(this.shark) != null;
   }

   private void swimThere() {
      if (this.ticks % REPATH_TICKS != 1) {
         return;
      }
      if (this.spot == null) {
         this.spot = Seabed.findNear(this.shark);
      }
      if (this.spot != null) {
         this.shark.getNavigation().moveTo(this.spot.getX() + 0.5, this.spot.getY() + 1.0, this.spot.getZ() + 0.5, SPEED);
      }
   }
}
