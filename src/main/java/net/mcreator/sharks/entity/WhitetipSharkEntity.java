package net.mcreator.sharks.entity;

import net.mcreator.sharks.entity.ai.BiteGoal;
import net.mcreator.sharks.entity.ai.HuntPlayersGoal;
import net.mcreator.sharks.entity.ai.HuntPreyGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.entity.behavior.Bolt;
import net.mcreator.sharks.entity.behavior.SharkLoot;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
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

/** The oceanic whitetip. Whoever bumps into it becomes its prey. */
public class WhitetipSharkEntity extends SwimmingAnimal {
   public WhitetipSharkEntity(EntityType<WhitetipSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.0, 20.0, 8.0, 16.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.1);
   }

   @Override
   public String defaultTexture() {
      return "whitetip";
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
      this.targetSelector.addGoal(4, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(5, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.WHITETIP_SHARK_PREY));
      this.targetSelector.addGoal(24, new HuntPlayersGoal(this));
      OceanGoals.watch(this, 25, 32.0F, BlacktipReefSharkEntity.class, BonnetheadSharkEntity.class, WaterAnimal.class);
      OceanGoals.flee(this, 28, 16.0F, 16.0, 16.0, Dolphin.class);
      OceanGoals.flee(this, 29, 4.0F, 16.0, 16.0, ShrakEntity.class, TigerSharkEntity.class, BullSharkEntity.class);
      OceanGoals.flee(this, 32, 16.0F, 16.0, 16.0, PilotFishEntity.class, RemoraEntity.class);
      OceanGoals.flee(this, 34, 32.0F, 1.0, 1.0, WaterAnimal.class);
      OceanGoals.roam(this, 35);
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
   public void awardKillScore(Entity victim, int score, DamageSource source) {
      super.awardKillScore(victim, score, source);
      SharkLoot.dropKillTrophy(this, victim, source);
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrLieOnLand(this, Animations.WALK, Animations.SPRINT);
   }
}
