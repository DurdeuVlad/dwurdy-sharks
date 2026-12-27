package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPlayersGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.ai.StayGoal;
import com.dwurdy.sharks.entity.ai.SwimToOwnerGoal;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Dryout;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.Nearby;
import com.dwurdy.sharks.entity.behavior.Sprint;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.item.SharkBucketItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** The leopard shark, a small shark that can be tamed, told to stay, and carried in a bucket together with its owner's name. */
public class LeopardSharkEntity extends TameableSwimmer {
   private static final double SPRINT_RANGE = 16.0;
   private static final double CATCH_UP_DISTANCE = 10.0;
   private static final double GIVE_UP_DISTANCE = 64.0;

   public LeopardSharkEntity(EntityType<LeopardSharkEntity> type, Level level) {
      super(type, level, 1);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.9, 15.0, 5.0, 16.0);
   }

   @Override
   public String defaultTexture() {
      return "leopardshark";
   }

   @Override
   protected float bodyScale() {
      return 0.85F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new StayGoal(this));
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(3, new BiteGoal(this, 1.2));
      this.goalSelector.addGoal(4, new SwimToOwnerGoal(this, 1.0, CATCH_UP_DISTANCE, GIVE_UP_DISTANCE));
      this.goalSelector.addGoal(5, new FollowParentGoal(this, 0.8));
      this.goalSelector.addGoal(6, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.FISH_BUCKET.get()), false));
      this.targetSelector.addGoal(7, new DefendOwnerGoal());
      this.targetSelector.addGoal(8, new HelpOwnerGoal());
      this.targetSelector.addGoal(9, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(10, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.LEOPARD_SHARK_PREY));
      this.targetSelector.addGoal(11, new HuntPlayersGoal(this, player -> !this.isOwnedBy(player)));
      OceanGoals.roam(this, 12);
      this.goalSelector.addGoal(13, new PanicGoal(this, 1.2));
      this.goalSelector.addGoal(14, new RandomLookAroundGoal(this));
      OceanGoals.watch(this, 15, 16.0F, WaterAnimal.class);
      OceanGoals.flee(this, 16, 32.0F, 1.0, 1.2, MegalodonEntity.class);
      OceanGoals.flee(this, 17, 16.0F, 1.0, 1.2,
         Dolphin.class, ShrakEntity.class, TigerSharkEntity.class, MakoSharkEntity.class, RemoraEntity.class, Drowned.class,
         AxodileEntity.class);
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
      BoatRamming.tick(this);
      if (this.isOrderedToSit()) {
         return;
      }
      EatDroppedFood.tick(this);
      if (Nearby.isTurnOf(this, 10)) {
         LivingEntity prey = this.getTarget();
         LivingEntity owner = this.getOwner();
         Sprint.run(this, prey != null && prey.isAlive() && this.closerThan(prey, SPRINT_RANGE)
            || owner != null && !this.closerThan(owner, CATCH_UP_DISTANCE) && this.closerThan(owner, GIVE_UP_DISTANCE), 0);
      }
   }

   /** Its owner tells it to stay or to come along. A water bucket picks it up. */
   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      ItemStack held = player.getItemInHand(hand);
      if (held.is(Items.WATER_BUCKET)) {
         SharkBucketItem.pickUp(this, player,
            this.isTame() ? DwurdySharksModItems.LEOPARD_SHARK_BUCKET_TAMED.get() : DwurdySharksModItems.LEOPARD_SHARK_BUCKET.get());
         return InteractionResult.sidedSuccess(this.level().isClientSide());
      }
      InteractionResult result = super.mobInteract(player, hand);
      if (hand == InteractionHand.MAIN_HAND && !this.isFood(held) && this.isTame() && this.isOwnedBy(player)
         && !(held.getItem() instanceof SpawnEggItem)) {
         if (!this.level().isClientSide()) {
            this.setOrderedToSit(!this.isOrderedToSit());
            this.setInSittingPose(this.isOrderedToSit());
            this.setAnimation(AnimalVisuals.REST);
         }
         return InteractionResult.sidedSuccess(this.level().isClientSide());
      }
      return result;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrIdle(this, state, Animations.WALK);
   }
}
