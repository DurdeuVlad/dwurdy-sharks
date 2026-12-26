package net.mcreator.sharks.entity;

import net.mcreator.sharks.entity.ai.BiteGoal;
import net.mcreator.sharks.entity.ai.HuntPlayersGoal;
import net.mcreator.sharks.entity.ai.HuntPreyGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.entity.behavior.Bolt;
import net.mcreator.sharks.entity.behavior.SharkFeeding;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The bull shark. Whoever bumps into it becomes its prey. */
public class BullSharkEntity extends SwimmingAnimal {
   public BullSharkEntity(EntityType<BullSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.9, 20.0, 8.0, 16.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
   }

   @Override
   public String defaultTexture() {
      return "bullshark";
   }

   @Override
   protected float bodyScale() {
      return 1.2F;
   }

   @Override
   protected double riderHeight() {
      return 0.5;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new BiteGoal(this, 15.0));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(3, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.BULL_SHARK_PREY));
      this.targetSelector.addGoal(40, new HuntPlayersGoal(this));
      OceanGoals.watch(this, 41, 16.0F, WaterAnimal.class);
      this.goalSelector.addGoal(42, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.FISH_BUCKET.get()), false));
      OceanGoals.flee(this, 43, 256.0F, 16.0, 16.0, ShrakEntity.class, TigerSharkEntity.class, Dolphin.class, RemoraEntity.class);
      OceanGoals.flee(this, 47, 32.0F, 1.0, 1.0, WaterAnimal.class);
      OceanGoals.roam(this, 48);
   }

   @Override
   protected void reactToHit() {
      Bolt.start(this, "sprint", 1);
   }

   @Override
   public void playerTouch(Player player) {
      super.playerTouch(player);
      markAsPrey(player);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), "dwurdysharks:shark_aid", () -> {
         SharkFeeding.bonus(player, DwurdySharksModMobEffects.JAWS, 3000, 0);
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, true, false));
      }, SoundEvents.PANDA_BITE);
      return true;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrLieOnLand(this, Animations.WALK, Animations.SPRINT);
   }
}
