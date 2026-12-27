package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.FleeGoal;
import com.dwurdy.sharks.entity.behavior.Nearby;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.AnimationTest;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowMobGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The land shark, which a megalodon gives birth to some time after eating an egg capsule. Tamed ones sit and follow
 * their owner. A wild one stays where it is: it only walks around once it is free to move, which starts with taming.
 */
public class LandSharkEntity extends TameableShark {
   /** Saved inverted, under the name it always had: true while the shark is free to move. */
   private static final String FREE_TO_MOVE_TAG = "Sitting";
   private static final RawAnimation SIT = Animations.loop("sit");
   private static final int CHECK_INTERVAL_TICKS = 10;
   // Unused, but part of the network format and the saved data of all 1.x versions.
   private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(LandSharkEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> TAMED = SynchedEntityData.defineId(LandSharkEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> IN_WATER = SynchedEntityData.defineId(LandSharkEntity.class, EntityDataSerializers.BOOLEAN);

   public LandSharkEntity(EntityType<LandSharkEntity> type, Level level) {
      super(type, level, 5);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.walker(0.3, 40.0, 10.0, 32.0);
   }

   @Override
   public String defaultTexture() {
      return "land_shark";
   }

   @Override
   protected float bodyScale() {
      return 1.0F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new RandomStrollGoal(this, 1.0) {
         @Override
         public boolean canUse() {
            return super.canUse() && LandSharkEntity.this.isFreeToMove();
         }

         @Override
         public boolean canContinueToUse() {
            return super.canContinueToUse() && LandSharkEntity.this.isFreeToMove();
         }
      });
      this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this) {
         @Override
         public boolean canUse() {
            return super.canUse() && LandSharkEntity.this.isFreeToMove();
         }

         @Override
         public boolean canContinueToUse() {
            return super.canContinueToUse() && LandSharkEntity.this.isFreeToMove();
         }
      });
      this.goalSelector.addGoal(3, new DefendOwnerGoal());
      this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.0, 16.0F, 2.0F) {
         @Override
         public boolean canUse() {
            return super.canUse() && LandSharkEntity.this.isFreeToMove();
         }

         @Override
         public boolean canContinueToUse() {
            return super.canContinueToUse() && LandSharkEntity.this.isFreeToMove();
         }
      });
      this.goalSelector.addGoal(5, new BreedGoal(this, 1.0) {
         @Override
         public boolean canUse() {
            return super.canUse() && LandSharkEntity.this.isFreeToMove();
         }

         @Override
         public boolean canContinueToUse() {
            return super.canContinueToUse() && LandSharkEntity.this.isFreeToMove();
         }
      });
      this.goalSelector.addGoal(6, new FollowParentGoal(this, 0.8) {
         @Override
         public boolean canUse() {
            return super.canUse() && LandSharkEntity.this.isFreeToMove();
         }

         @Override
         public boolean canContinueToUse() {
            return super.canContinueToUse() && LandSharkEntity.this.isFreeToMove();
         }
      });
      this.goalSelector.addGoal(7, new BiteGoal(this, 1.0));
      this.targetSelector.addGoal(8, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(9, new HuntWildGoal<>(ThalassogerEntity.class));
      this.targetSelector.addGoal(10, new HuntWildGoal<>(CookiecutterSharkEntity.class));
      this.goalSelector.addGoal(11, new RandomLookAroundGoal(this) {
         @Override
         public boolean canUse() {
            return super.canUse() && LandSharkEntity.this.isFreeToMove();
         }

         @Override
         public boolean canContinueToUse() {
            return super.canContinueToUse() && LandSharkEntity.this.isFreeToMove();
         }
      });
      this.goalSelector.addGoal(12, new FloatGoal(this) {
         @Override
         public boolean canUse() {
            return super.canUse() && LandSharkEntity.this.isDeepInWater();
         }

         @Override
         public boolean canContinueToUse() {
            return super.canContinueToUse() && LandSharkEntity.this.isDeepInWater();
         }
      });
      this.goalSelector.addGoal(13, new FollowMobGoal(this, 1.0, 32.0F, 5.0F) {
         @Override
         public boolean canUse() {
            return super.canUse() && LandSharkEntity.this.isFreeToMove();
         }

         @Override
         public boolean canContinueToUse() {
            return super.canContinueToUse() && LandSharkEntity.this.isFreeToMove();
         }
      });
      this.goalSelector.addGoal(14, new FleeWhenFreeGoal<>(Dolphin.class));
      this.goalSelector.addGoal(15, new FleeWhenFreeGoal<>(ShrakEntity.class));
      this.goalSelector.addGoal(16, new FleeWhenFreeGoal<>(TigerSharkEntity.class));
      this.goalSelector.addGoal(17, new FleeWhenFreeGoal<>(MakoSharkEntity.class));
      this.goalSelector.addGoal(18, new FleeWhenFreeGoal<>(RemoraEntity.class));
      this.goalSelector.addGoal(19, new FleeWhenFreeGoal<>(Drowned.class));
      this.goalSelector.addGoal(20, new FleeWhenFreeGoal<>(AxodileEntity.class));
   }

   private boolean isFreeToMove() {
      return this.getPersistentData().getBooleanOr(FREE_TO_MOVE_TAG, false);
   }

   /** It walks along the bottom of shallow water and only swims up where the water is three blocks deep. */
   private boolean isDeepInWater() {
      return !this.isInWater() || this.isLiquidAt(1.0) && this.isLiquidAt(1.5) && this.isLiquidAt(2.0);
   }

   private boolean isLiquidAt(double height) {
      return this.level().getBlockState(BlockPos.containing(this.getX(), this.getY() + height, this.getZ())).getBlock() instanceof LiquidBlock;
   }

   @Override
   public void baseTick() {
      super.baseTick();
      if (this.level().isClientSide() || !Nearby.isTurnOf(this, CHECK_INTERVAL_TICKS)) {
         return;
      }
      // The pose is not saved, so it is restored here.
      this.setShiftKeyDown(this.isTame() && !this.isFreeToMove());
      if (this.isInWater()) {
         this.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY, 20, 3, true, false));
         this.setAnimation("swim");
      } else {
         this.setAnimation(AnimalVisuals.REST);
      }
   }

   /** Its owner makes it sit down or get up, unless the hand held food to heal it with. */
   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      boolean healing = this.isOwnedBy(player) && this.isHealedBy(player.getItemInHand(hand));
      InteractionResult result = super.mobInteract(player, hand);
      if (!this.level().isClientSide() && !healing && this.isOwnedBy(player)) {
         this.getPersistentData().putBoolean(FREE_TO_MOVE_TAG, !this.isFreeToMove());
         this.setShiftKeyDown(!this.isFreeToMove());
      }
      return result;
   }

   @Override
   public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
      if (!this.level().isClientSide() && !this.isInWater()) {
         this.setAnimation("hurt");
      }
      return !source.is(DamageTypes.DROWN) && super.hurtServer(level, source, amount);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SITTING, false);
      builder.define(TAMED, false);
      builder.define(IN_WATER, false);
   }

   @Override
   public void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("DataSitting", this.entityData.get(SITTING));
      tag.putBoolean("DataTamed", this.entityData.get(TAMED));
      tag.putBoolean("DataInWater", this.entityData.get(IN_WATER));
   }

   @Override
   public void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      this.entityData.set(SITTING, tag.getBooleanOr("DataSitting", this.entityData.get(SITTING)));
      this.entityData.set(TAMED, tag.getBooleanOr("DataTamed", this.entityData.get(TAMED)));
      this.entityData.set(IN_WATER, tag.getBooleanOr("DataInWater", this.entityData.get(IN_WATER)));
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.WOLF_STEP.value(), 0.15F, 1.0F);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.ARMADILLO_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ARMADILLO_DEATH;
   }

   @Override
   public RawAnimation movementAnimation(AnimationTest<?> state) {
      if (Animations.isMoving(state) && !this.isVehicle()) {
         return Animations.WALK;
      }
      if (this.isInWater()) {
         return Animations.SWIM;
      }
      return this.isShiftKeyDown() || this.isVehicle() && state.isMoving() ? SIT : Animations.IDLE;
   }

   private final class FleeWhenFreeGoal<T extends LivingEntity> extends FleeGoal<T> {
      private FleeWhenFreeGoal(Class<T> enemy) {
         super(LandSharkEntity.this, enemy, 32.0F, 1.0, 1.2);
      }

      @Override
      public boolean canUse() {
         return super.canUse() && LandSharkEntity.this.isFreeToMove();
      }

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse() && LandSharkEntity.this.isFreeToMove();
      }
   }
}
