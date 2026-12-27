package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.StayGoal;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.Nearby;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksItemTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.AnimationTest;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * The shark minion that hatches from a thrown mutated egg. It stores the fish it finds, and fills its owner's empty
 * buckets with them.
 */
public class SharkMinionEntity extends TameableShark {
   private static final RawAnimation SIT = Animations.loop("sit");
   /** Where Ben's Sharks kept its count. */
   private static final String STORAGE_TAG = "SharkStorage";
   private static final int INTERVAL_TICKS = 20;
   private static final double SEARCH_SIDE = 8.0;
   private static final double REACH_SIDE = 2.5;
   private static final double BITE_REACH_SQR = 2.25;
   private static final int CHEWING_TICKS = 60;
   /** Ticks until it gives the bucket back, 0 while it has none. */
   private int chewingTicks;

   public SharkMinionEntity(EntityType<SharkMinionEntity> type, Level level) {
      super(type, level, 1);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.walker(0.2, 10.0, 5.0, 16.0);
   }

   @Override
   public String defaultTexture() {
      return "sharkminion";
   }

   @Override
   protected float bodyScale() {
      return 1.0F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new StayGoal(this));
      this.goalSelector.addGoal(2, new FloatGoal(this));
      this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.0, 10.0F, 2.0F));
      this.goalSelector.addGoal(4, new BiteGoal(this, 1.0, BITE_REACH_SQR));
      this.goalSelector.addGoal(5, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(11, new RandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(12, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HelpOwnerGoal());
      this.targetSelector.addGoal(2, new DefendOwnerGoal());
      this.targetSelector.addGoal(5, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(6, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.SHARK_MINION_PREY) {
         @Override
         public boolean canUse() {
            return !SharkMinionEntity.this.isOrderedToSit() && super.canUse();
         }
      });
   }

   /** Somebody made it, so it stays, and it does not take the place of a wild animal in the count of Minecraft. */
   @Override
   public boolean requiresCustomPersistence() {
      return true;
   }

   @Override
   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   @Override
   public boolean canDrownInFluidType(FluidType type) {
      return false;
   }

   @Override
   public void baseTick() {
      super.baseTick();
      if (this.level().isClientSide()) {
         return;
      }
      if (this.isInWater() && Nearby.isTurnOf(this, 10)) {
         this.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY, 20, 3, true, false));
      }
      if (Nearby.isTurnOf(this, INTERVAL_TICKS)) {
         this.collectFish();
      }
      if (this.chewingTicks > 0 && --this.chewingTicks == 0) {
         this.giveBucketBack();
      }
   }

   // ---- fish ----

   public int storedFish() {
      return (int)this.getPersistentData().getDoubleOr(STORAGE_TAG, 0.0);
   }

   private void setStoredFish(int count) {
      this.getPersistentData().putDouble(STORAGE_TAG, count);
   }

   private void collectFish() {
      if (!this.isAlive() || this.storedFish() >= DwurdySharksConfig.MINION_STORAGE_LIMIT.get()) {
         return;
      }
      ItemEntity fish = Nearby.closest(this, ItemEntity.class, SEARCH_SIDE, item -> item.getItem().is(DwurdySharksItemTags.SHARK_MINION_COLLECTS));
      if (fish == null) {
         return;
      }
      if (!this.isOrderedToSit()) {
         this.getNavigation().moveTo(fish, 1.0);
      }
      if (fish.getBoundingBox().intersects(Nearby.cube(this, REACH_SIDE))) {
         EatDroppedFood.eatOne(this, fish);
         this.setStoredFish(this.storedFish() + 1);
      }
   }

   private void chew(Player player, InteractionHand hand) {
      if (this.chewingTicks > 0) {
         return;
      }
      if (!player.getAbilities().instabuild) {
         player.getItemInHand(hand).shrink(1);
      }
      if (this.storedFish() == 0) {
         player.sendOverlayMessage(Component.translatable("message.dwurdysharks.minion_empty"));
      }
      this.swing(InteractionHand.MAIN_HAND, true);
      this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
      this.chewingTicks = CHEWING_TICKS;
   }

   private void giveBucketBack() {
      this.swing(InteractionHand.MAIN_HAND, true);
      this.playSound(SoundEvents.PLAYER_BURP, 1.0F, 1.0F);
      int fish = this.storedFish();
      if (fish > 0) {
         this.setStoredFish(fish - 1);
      }
      if (this.level() instanceof ServerLevel level) {
         this.spawnAtLocation(level, fish > 0 ? DwurdySharksModItems.FISH_BUCKET.get() : Items.BUCKET);
      }
   }

   /** The bucket it was chewing on is not lost with it. */
   @Override
   protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
      super.dropCustomDeathLoot(level, source, recentlyHit);
      if (this.chewingTicks > 0) {
         this.spawnAtLocation(level, Items.BUCKET);
      }
   }

   // ---- owner ----

   /** Its owner makes it sit down or get up, or hands it an empty bucket. */
   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      ItemStack held = player.getItemInHand(hand);
      boolean owned = this.isTame() && this.isOwnedBy(player);
      if (owned && held.is(Items.BUCKET)) {
         if (!this.level().isClientSide()) {
            this.chew(player, hand);
         }
         return InteractionResult.SUCCESS;
      }
      InteractionResult result = super.mobInteract(player, hand);
      if (owned && hand == InteractionHand.MAIN_HAND && !this.isFood(held) && !player.getOffhandItem().is(Items.BUCKET)
         && !(held.getItem() instanceof SpawnEggItem)) {
         if (!this.level().isClientSide()) {
            this.setOrderedToSit(!this.isOrderedToSit());
            this.setInSittingPose(this.isOrderedToSit());
         }
         return InteractionResult.SUCCESS;
      }
      return result;
   }

   @Override
   public void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("ChewingTicks", this.chewingTicks);
   }

   @Override
   public void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      this.chewingTicks = tag.getIntOr("ChewingTicks", 0);
      // Saved by Ben's Sharks.
      if (tag.getBooleanOr("DataSitting", false)) {
         this.setOrderedToSit(true);
         this.setInSittingPose(true);
      }
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.TROPICAL_FISH_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.TROPICAL_FISH_DEATH;
   }

   @Override
   public RawAnimation movementAnimation(AnimationTest<?> state) {
      if (this.isInSittingPose()) {
         return SIT;
      }
      return Animations.isMoving(state) ? Animations.WALK : Animations.IDLE;
   }
}
