package net.mcreator.sharks.entity;

import net.mcreator.sharks.entity.ai.BiteGoal;
import net.mcreator.sharks.entity.ai.HuntPlayersGoal;
import net.mcreator.sharks.entity.ai.HuntPreyGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.entity.behavior.BoatRamming;
import net.mcreator.sharks.entity.behavior.Bolt;
import net.mcreator.sharks.entity.behavior.Dryout;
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
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The great white shark. Its class keeps the short name the mod started with. */
public class ShrakEntity extends SwimmingAnimal {
   public ShrakEntity(EntityType<ShrakEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.0, 40.0, 15.0, 32.0).add(Attributes.KNOCKBACK_RESISTANCE, 5.0);
   }

   @Override
   public String defaultTexture() {
      return "greatwhite";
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
      this.goalSelector.addGoal(1, new BiteGoal(this, 15.0));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(3, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.GREATWHITESHARK_PREY));
      this.targetSelector.addGoal(11, new HuntPlayersGoal(this));
      OceanGoals.watch(this, 12, 16.0F, WaterAnimal.class);
      OceanGoals.flee(this, 13, 32.0F, 16.0, 16.0, MegalodonEntity.class, Dolphin.class);
      OceanGoals.flee(this, 15, 4.0F, 16.0, 16.0, TigerSharkEntity.class);
      OceanGoals.flee(this, 16, 16.0F, 16.0, 16.0, RemoraEntity.class);
      OceanGoals.flee(this, 17, 32.0F, 1.0, 1.0, WaterAnimal.class);
      OceanGoals.roam(this, 18);
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
      BoatRamming.tick(this);
   }

   @Override
   protected void reactToHit() {
      Bolt.start(this, "sprint", 1);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), "dwurdysharks:shark_aid", () -> {
         SharkFeeding.bonus(player, DwurdySharksModMobEffects.JAWS, 6000, 0);
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, true, false));
      }, SoundEvents.PANDA_BITE);
      return true;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrLieOnLand(this, Animations.SWIM, Animations.SPRINT);
   }

   @Override
   public int animationBlendTicks() {
      return 2;
   }
}
