package net.mcreator.sharks.entity;

import net.mcreator.sharks.DwurdySharksMod;
import net.mcreator.sharks.entity.ai.BiteGoal;
import net.mcreator.sharks.entity.ai.HuntPreyGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.entity.behavior.BoatRamming;
import net.mcreator.sharks.entity.behavior.EatDroppedFood;
import net.mcreator.sharks.entity.behavior.EntityGriefing;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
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
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The axodile, part axolotl, part crocodile. It leaps out of the water and breaks through ice. */
public class AxodileEntity extends SwimmingAnimal {
   private static final RawAnimation SWIM_SLOWLY = Animations.loop("idlewater");
   private static final RawAnimation SWIM_FAST = Animations.loop("swimfast");
   private static final RawAnimation IDLE_ON_LAND = Animations.loop("idle_land");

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
