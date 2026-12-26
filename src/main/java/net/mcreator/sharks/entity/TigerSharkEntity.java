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
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The tiger shark, happy to eat nearly anything a player offers. */
public class TigerSharkEntity extends SwimmingAnimal {
   public TigerSharkEntity(EntityType<TigerSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.15, 30.0, 12.0, 16.0).add(Attributes.KNOCKBACK_RESISTANCE, 2.5).add(Attributes.STEP_HEIGHT, 1.0);
   }

   @Override
   public String defaultTexture() {
      return "tigershark";
   }

   @Override
   protected float bodyScale() {
      return 1.75F;
   }

   @Override
   protected double riderHeight() {
      return 0.5;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new BiteGoal(this, 15.0));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(3, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.TIGER_SHARK_PREY));
      this.targetSelector.addGoal(13, new HuntPlayersGoal(this));
      OceanGoals.watch(this, 14, 16.0F, WaterAnimal.class);
      this.goalSelector.addGoal(15, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.FISH_BUCKET.get()), false));
      this.goalSelector.addGoal(16, new TemptGoal(this, 1.0, Ingredient.of(Items.COD), false));
      this.goalSelector.addGoal(17, new TemptGoal(this, 1.0, Ingredient.of(Items.SALMON), false));
      OceanGoals.flee(this, 18, 16.0F, 16.0, 16.0, MegalodonEntity.class);
      OceanGoals.flee(this, 19, 4.0F, 16.0, 16.0, ShrakEntity.class);
      OceanGoals.flee(this, 20, 16.0F, 16.0, 16.0, Dolphin.class, RemoraEntity.class);
      OceanGoals.flee(this, 22, 32.0F, 1.0, 1.0, WaterAnimal.class);
      OceanGoals.roam(this, 23);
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
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrLieOnLand(this, Animations.WALK, Animations.SPRINT);
   }

   @Override
   public int animationBlendTicks() {
      return 2;
   }
}
