package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.behavior.Despawn;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;

/** A shark that can be won over with cod, and healed with it afterwards. */
public abstract class TameableShark extends TamableAnimal implements OceanAnimal {
   private static final AnimalVisuals.Slots SLOTS = new AnimalVisuals.Slots(
      SynchedEntityData.defineId(TameableShark.class, EntityDataSerializers.BOOLEAN),
      SynchedEntityData.defineId(TameableShark.class, EntityDataSerializers.STRING),
      SynchedEntityData.defineId(TameableShark.class, EntityDataSerializers.STRING));

   private final AnimalVisuals visuals = new AnimalVisuals(this, SLOTS);

   protected TameableShark(EntityType<? extends TameableShark> type, Level level, int experience) {
      super(type, level);
      this.xpReward = experience;
   }

   /** How much bigger the animal is than the size its entity type was registered with. */
   protected abstract float bodyScale();

   /** False while the shark is after someone's pet: it leaves tamed animals alone. */
   protected boolean isTargetFairGame() {
      return !(this.getTarget() instanceof TamableAnimal pet && pet.isTame());
   }

   @Override
   public AnimalVisuals visuals() {
      return this.visuals;
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      SLOTS.define(this.entityData, this.defaultTexture());
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      this.visuals.save(tag);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.visuals.load(tag);
   }

   @Override
   public void tick() {
      Despawn.tick(this);
      this.visuals.tick();
      super.tick();
   }

   @Override
   public void aiStep() {
      super.aiStep();
      this.updateSwingTime();
   }

   @Override
   public EntityDimensions getDimensions(Pose pose) {
      return super.getDimensions(pose).scale(this.bodyScale());
   }

   /** The game asks for this where later versions have the entity tag aquatic, for example for Impaling. */
   @Override
   public MobType getMobType() {
      return MobType.WATER;
   }

   @Override
   public boolean isFood(ItemStack stack) {
      return stack.is(Items.COD);
   }

   @Override
   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return !this.isTame();
   }

   @Override
   public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob mate) {
      return Offspring.of(this, level);
   }

   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      ItemStack held = player.getItemInHand(hand);
      if (held.getItem() instanceof SpawnEggItem) {
         return super.mobInteract(player, hand);
      }

      boolean food = this.isFood(held);
      if (this.level().isClientSide()) {
         return food || this.isTame() && this.isOwnedBy(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
      }

      if (this.isTame() && !this.isOwnedBy(player)) {
         return InteractionResult.CONSUME;
      }
      if (this.isHealedBy(held)) {
         this.usePlayerItem(player, hand, held);
         FoodProperties properties = held.getFoodProperties(this);
         this.heal(properties != null ? properties.getNutrition() : 1.0F);
         return InteractionResult.CONSUME;
      }
      if (this.isTame() || !food) {
         return super.mobInteract(player, hand);
      }
      if (!DwurdySharksConfig.TAMING_ENABLED.get()) {
         return InteractionResult.PASS;
      }
      this.usePlayerItem(player, hand, held);
      if (this.random.nextInt(DwurdySharksConfig.TAMING_CHANCE_ONE_IN.get()) == 0 && !ForgeEventFactory.onAnimalTame(this, player)) {
         this.tame(player);
         this.level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED);
      } else {
         this.level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED);
      }
      return InteractionResult.CONSUME;
   }

   protected boolean isHealedBy(ItemStack held) {
      return this.isTame() && this.isFood(held) && this.getHealth() < this.getMaxHealth();
   }

   /** Turns on whoever hurt the owner. */
   protected final class DefendOwnerGoal extends OwnerHurtByTargetGoal {
      public DefendOwnerGoal() {
         super(TameableShark.this);
      }

      @Override
      public boolean canUse() {
         return super.canUse() && TameableShark.this.isTargetFairGame();
      }

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse() && TameableShark.this.isTargetFairGame();
      }
   }

   /** Joins in when the owner attacks something. */
   protected final class HelpOwnerGoal extends OwnerHurtTargetGoal {
      public HelpOwnerGoal() {
         super(TameableShark.this);
      }

      @Override
      public boolean canUse() {
         return super.canUse() && TameableShark.this.isTargetFairGame();
      }

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse() && TameableShark.this.isTargetFairGame();
      }
   }

   /** Hunts the nearest animal of a kind. */
   protected final class HuntWildGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
      public HuntWildGoal(Class<T> prey) {
         super(TameableShark.this, prey, true, false);
      }

      @Override
      public boolean canUse() {
         return super.canUse() && TameableShark.this.isTargetFairGame();
      }

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse() && TameableShark.this.isTargetFairGame();
      }
   }
}
