package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.Leap;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.EntityCooldown;
import com.dwurdy.sharks.entity.behavior.EntityGriefing;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** The axodile, part axolotl, part crocodile. It leaps out of the water and breaks through ice. */
public class AxodileEntity extends SwimmingAnimal {
   private static final RawAnimation SWIM_SLOWLY = Animations.loop("idlewater");
   private static final RawAnimation SWIM_FAST = Animations.loop("swimfast");
   private static final RawAnimation IDLE_ON_LAND = Animations.loop("idle_land");
   private static final String LEAP_COOLDOWN = "dwurdysharks_leap_until";
   private static final int LEAP_COOLDOWN_TICKS = 40;
   private static final double LEAP_RANGE = 12.0;

   public AxodileEntity(EntityType<AxodileEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(2.0, 20.0, 8.0, 24.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
         .add(Attributes.ARMOR, 20.0);
   }

   @Override
   public String defaultTexture() {
      return "axodile";
   }

   @Override
   protected float bodyScale() {
      return 1.5F;
   }

   @Override
   protected double riderHeight() {
      return 0.5;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new BiteGoal(this, 1.2, 4.0));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      OceanGoals.roam(this, 3);
      OceanGoals.watch(this, 4, 256.0F, Turtle.class);
      this.targetSelector.addGoal(5, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.AXODILE_PREY));
      this.goalSelector.addGoal(81, new LeapAtTargetGoal(this, 0.5F));
      OceanGoals.flee(this, 82, 32.0F, 1.0, 1.2,
         WaterAnimal.class, MegalodonEntity.class, BaskingSharkEntity.class, ShrakEntity.class, TigerSharkEntity.class);
   }

   @Override
   protected void behave() {
      this.moveOnLand();
      this.leapOutOfWater();
      this.leapAtTarget();
      this.breakIce();
      EatDroppedFood.tick(this);
      BoatRamming.tick(this);
   }

   private void moveOnLand() {
      double rising = this.getDeltaMovement().y;
      if (rising >= 0.0 && !this.isInWaterOrBubble()) {
         this.setAnimation(rising > 0.0 ? "landjump" : "idle");
      }
   }

   private void leapOutOfWater() {
      if (this.isUnderWater() && this.level().isEmptyBlock(this.blockAbove())) {
         this.setDeltaMovement(this.getDeltaMovement().with(Direction.Axis.Y, 1.0));
         this.setAnimation("landjump");
         this.level().playSound(null, this.blockPosition(), SoundEvents.DOLPHIN_JUMP, SoundSource.BLOCKS, 0.25F, 1.0F);
      }
   }

   /** Out of the water at whoever stands on the shore or on the ice, and on land over the last blocks to the target. */
   private void leapAtTarget() {
      LivingEntity target = this.getTarget();
      if (target == null || !target.isAlive() || !DwurdySharksConfig.AXODILES_LEAP.get() || !this.closerThan(target, LEAP_RANGE)) {
         return;
      }
      boolean higher = target.getY() > this.getY() + 1.0;
      if (this.isInWater()) {
         BlockState above = this.level().getBlockState(this.blockAbove());
         if ((above.isAir() || above.is(BlockTags.ICE)) && (higher || !this.closerThan(target, 2.0) && !target.isInWater()) && this.startLeap()) {
            this.setAnimation("landjump");
            Leap.at(this, target, 1.2, 1.0);
         }
      } else if (this.onGround() && (higher || !this.closerThan(target, 3.0)) && this.startLeap()) {
         this.setAnimation("landjumpold");
         Leap.at(this, target, 0.6, 0.5);
      }
   }

   private boolean startLeap() {
      return EntityCooldown.tryStart(this, LEAP_COOLDOWN, LEAP_COOLDOWN_TICKS);
   }

   /** Thin ice turns back into water. Thick ice breaks, and the axodile shoots up for a moment. */
   public void breakIce() {
      BlockPos above = this.blockAbove();
      BlockState ice = this.level().getBlockState(above);
      if (!ice.is(BlockTags.ICE) || !EntityGriefing.isAllowed(this)) {
         return;
      }
      this.level().destroyBlock(above, false, this);
      if (ice.is(Blocks.ICE) || ice.is(Blocks.FROSTED_ICE)) {
         this.level().setBlock(above, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
      } else {
         this.setDeltaMovement(0.0, 1.0, 0.0);
         DwurdySharksMod.queueServerWork(2, () -> this.setDeltaMovement(Vec3.ZERO));
      }
   }

   private BlockPos blockAbove() {
      return BlockPos.containing(this.getX(), this.getY() + 1.0, this.getZ());
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.TURTLE_AMBIENT_LAND;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.TURTLE_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.TURTLE_DEATH;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      if (Animations.isMoving(state)) {
         return SWIM_SLOWLY;
      }
      return this.isInWaterOrBubble() ? SWIM_FAST : IDLE_ON_LAND;
   }

   @Override
   public int animationBlendTicks() {
      return 3;
   }
}
