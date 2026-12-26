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
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The slow Greenland shark of the cold seas, which eats rotten flesh. */
public class GreenlandSharkEntity extends SwimmingAnimal {
   public GreenlandSharkEntity(EntityType<GreenlandSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.6, 40.0, 7.0, 32.0).add(Attributes.KNOCKBACK_RESISTANCE, 3.0);
   }

   @Override
   public String defaultTexture() {
      return "greenlandshark";
   }

   @Override
   protected float bodyScale() {
      return 2.0F;
   }

   @Override
   protected double riderHeight() {
      return 0.5;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(2, new BiteGoal(this, 1.0));
      this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, Ingredient.of(Items.ROTTEN_FLESH), false));
      this.targetSelector.addGoal(4, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.GREENLAND_SHARK_PREY));
      this.targetSelector.addGoal(15, new HuntPlayersGoal(this));
      OceanGoals.flee(this, 15, 32.0F, 1.0, 1.2, MegalodonEntity.class);
      OceanGoals.flee(this, 16, 16.0F, 1.0, 1.2, CookiecutterSharkEntity.class);
      OceanGoals.roam(this, 17);
      this.goalSelector.addGoal(18, new PanicGoal(this, 1.2));
   }

   @Override
   protected void reactToHit() {
      Bolt.start(this, "sprint", 1);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), null, () -> {
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, true, false));
      }, SoundEvents.PANDA_BITE);
      return true;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrLieOnLand(this, Animations.SWIM, Animations.SPRINT);
   }
}
