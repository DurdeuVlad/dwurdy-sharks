package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPlayersGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Bolt;
import com.dwurdy.sharks.entity.behavior.Dryout;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.Nearby;
import com.dwurdy.sharks.entity.behavior.SharkFeeding;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.GlowSquid;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** The nurse shark. It keeps its owner company in the water. */
public class NurseSharkEntity extends TameableSwimmer {
   private static final double SPEED_BESIDE_OWNER = 1.25;

   public NurseSharkEntity(EntityType<NurseSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.9, 20.0, 6.0, 32.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.25);
   }

   @Override
   public String defaultTexture() {
      return "nurse";
   }

   @Override
   protected float bodyScale() {
      return 1.05F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.FISH_BUCKET.get()), false));
      this.targetSelector.addGoal(2, new HelpOwnerGoal());
      this.goalSelector.addGoal(3, new DefendOwnerGoal());
      this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(5, new FollowParentGoal(this, 0.8));
      this.goalSelector.addGoal(6, new BiteGoal(this, 1.2));
      this.targetSelector.addGoal(7, new HurtByTargetGoal(this));
      OceanGoals.roam(this, 8);
      this.targetSelector.addGoal(9, new HuntWildGoal<>(CookiecutterSharkEntity.class));
      this.targetSelector.addGoal(10, new HuntWildGoal<>(Squid.class));
      this.targetSelector.addGoal(11, new HuntWildGoal<>(GlowSquid.class));
      this.targetSelector.addGoal(12, new HuntPlayersGoal(this, player -> !this.isOwnedBy(player)));
      this.goalSelector.addGoal(12, new PanicGoal(this, 1.2));
      this.goalSelector.addGoal(13, new RandomLookAroundGoal(this));
      OceanGoals.watch(this, 15, 16.0F, WaterAnimal.class);
      OceanGoals.flee(this, 16, 32.0F, 1.0, 1.2, MegalodonEntity.class);
      OceanGoals.flee(this, 17, 16.0F, 1.0, 1.2,
         Dolphin.class, ShrakEntity.class, TigerSharkEntity.class, MakoSharkEntity.class, RemoraEntity.class, Drowned.class,
         AxodileEntity.class);
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
      if (Nearby.isTurnOf(this, 10)) {
         this.followOwner();
      }
      if (Nearby.isTurnOf(this, 100)) {
         this.keepUpWithOwner();
      }
      EatDroppedFood.tick(this);
      BoatRamming.tick(this);
   }

   /** Swims to the owner while the owner is in or on the water and any player is near. */
   public void followOwner() {
      if (!(this.getOwner() instanceof Player owner) || this.level().getEntitiesOfClass(Player.class, Nearby.cube(this, 64.0)).isEmpty()) {
         return;
      }
      BlockPos feet = owner.blockPosition();
      if (!this.level().getFluidState(feet).is(FluidTags.WATER) && !this.level().getFluidState(feet.below()).is(FluidTags.WATER)) {
         return;
      }
      this.getNavigation().moveTo(owner.getX(), owner.getY(), owner.getZ(), 1.0);
      if (this.isInWaterOrBubble()) {
         this.getAttribute(ForgeMod.SWIM_SPEED.get()).setBaseValue(SPEED_BESIDE_OWNER);
      }
   }

   private void keepUpWithOwner() {
      if (this.getOwner() instanceof Player && this.isInWaterOrBubble()) {
         this.setAnimation("sprint");
         this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1, true, false));
         this.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 600, 1, true, false));
      }
   }

   @Override
   protected void reactToHit() {
      Bolt.start(this, "sprint", 1);
   }

   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      InteractionResult result = super.mobInteract(player, hand);
      SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), DwurdySharksConfig.NURSE_SHARK_COOLDOWN_SECONDS, null, () -> {
         if (DwurdySharksConfig.FEEDING_BONUS_DURATION_PERCENT.get() > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.HEAL, 5, 1, false, false));
         }
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, true, false));
      }, SoundEvents.FOX_BITE);
      return result;
   }

   /** Its owner recovers beside it. */
   @Override
   public void playerTouch(Player player) {
      super.playerTouch(player);
      if (!this.level().isClientSide() && this.isOwnedBy(player)) {
         player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, true));
      }
   }

   @Override
   public double getPassengersRidingOffset() {
      return super.getPassengersRidingOffset() + 0.5;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrIdle(this, state, Animations.WALK);
   }

   @Override
   public int animationBlendTicks() {
      return 2;
   }
}
