package net.mcreator.sharks.entity;

import net.mcreator.sharks.entity.ai.BiteGoal;
import net.mcreator.sharks.entity.ai.HuntPlayersGoal;
import net.mcreator.sharks.entity.ai.HuntPreyGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.entity.behavior.Bolt;
import net.mcreator.sharks.entity.behavior.SharkFeeding;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The lemon shark, friend of the smaller reef sharks. */
public class LemonSharkEntity extends BreedingShark {
   public LemonSharkEntity(EntityType<LemonSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.0, 20.0, 8.0, 8.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.2);
   }

   @Override
   public String defaultTexture() {
      return "lemonshark";
   }

   @Override
   protected float bodyScale() {
      return 1.1F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new BiteGoal(this, 15.0));
      this.goalSelector.addGoal(2, new FollowParentGoal(this, 1.0));
      this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
      this.targetSelector.addGoal(4, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(5, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.LEMON_SHARK_PREY));
      this.targetSelector.addGoal(11, new HuntPlayersGoal(this));
      this.goalSelector.addGoal(12, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.FISH_BUCKET.get()), false));
      this.goalSelector.addGoal(13, new TemptGoal(this, 1.0, Ingredient.of(Items.COD), false));
      this.goalSelector.addGoal(14, new TemptGoal(this, 1.0, Ingredient.of(Items.SALMON), false));
      OceanGoals.watch(this, 15, 32.0F, BlacktipReefSharkEntity.class, BonnetheadSharkEntity.class, WaterAnimal.class);
      OceanGoals.flee(this, 18, 16.0F, 16.0, 16.0, Dolphin.class);
      OceanGoals.flee(this, 19, 4.0F, 16.0, 16.0, ShrakEntity.class, TigerSharkEntity.class, BullSharkEntity.class);
      OceanGoals.flee(this, 22, 16.0F, 16.0, 16.0, RemoraEntity.class);
      OceanGoals.flee(this, 23, 32.0F, 1.0, 1.0, WaterAnimal.class);
      OceanGoals.roam(this, 24);
   }

   @Override
   protected void reactToHit() {
      Bolt.start(this, "sprint", 1);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), "dwurdysharks:pleasure", () -> {
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, true, false));
      }, SoundEvents.PANDA_BITE);
      return true;
   }

   @Override
   public boolean isFood(ItemStack stack) {
      return stack.is(Items.COD);
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrLieOnLand(this, Animations.WALK, Animations.SPRINT);
   }
}
