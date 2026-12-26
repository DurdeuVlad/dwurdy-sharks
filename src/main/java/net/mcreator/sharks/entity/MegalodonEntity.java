package net.mcreator.sharks.entity;

import net.mcreator.sharks.entity.ai.BiteGoal;
import net.mcreator.sharks.entity.ai.HuntPlayersGoal;
import net.mcreator.sharks.entity.ai.HuntPreyGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.entity.behavior.Advancements;
import net.mcreator.sharks.entity.behavior.BoatRamming;
import net.mcreator.sharks.entity.behavior.Bolt;
import net.mcreator.sharks.entity.behavior.Dryout;
import net.mcreator.sharks.entity.behavior.SharkFeeding;
import net.mcreator.sharks.entity.behavior.SharkLoot;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The megalodon, back from extinction. */
public class MegalodonEntity extends SwimmingAnimal {
   private static final RawAnimation DYING = RawAnimation.begin().thenPlay("death");

   public MegalodonEntity(EntityType<MegalodonEntity> type, Level level) {
      super(type, level, 20);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.3, 150.0, 20.0, 64.0).add(Attributes.KNOCKBACK_RESISTANCE, 5.0)
         .add(Attributes.ARMOR, 5.0).add(Attributes.STEP_HEIGHT, 1.0);
   }

   @Override
   public String defaultTexture() {
      return "megalodon";
   }

   @Override
   protected float bodyScale() {
      return 4.5F;
   }

   @Override
   protected double riderHeight() {
      return 2.0;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new BiteGoal(this, 15.0));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(3, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.MEGALODON_PREY));
      this.targetSelector.addGoal(21, new HuntPlayersGoal(this));
      OceanGoals.watch(this, 22, 16.0F, WaterAnimal.class);
      OceanGoals.flee(this, 23, 32.0F, 16.0, 16.0, RemoraEntity.class);
      OceanGoals.flee(this, 24, 32.0F, 1.0, 1.0, WaterAnimal.class);
      OceanGoals.roam(this, 25);
      this.goalSelector.addGoal(26, new TryFindWaterGoal(this));
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
      this.stayBelowSurface();
      BoatRamming.tick(this);
   }

   /** So much shark would float half out of the water, so air above it pushes it down again. */
   private void stayBelowSurface() {
      if (this.isInWaterOrBubble() && (this.isAirAt(0.1) || this.isAirAt(1.0) || this.isAirAt(2.0))) {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.5, 0.0));
      }
   }

   private boolean isAirAt(double height) {
      return this.level().getBlockState(BlockPos.containing(this.getX(), this.getY() + height, this.getZ())).is(Blocks.AIR);
   }

   @Override
   protected void reactToHit() {
      Bolt.start(this, "sprint", 1);
   }

   @Override
   public void playerTouch(Player player) {
      super.playerTouch(player);
      Advancements.award(player, "dwurdysharks:the_meg");
      markAsPrey(player);
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      this.setAnimation("death");
   }

   @Override
   public void awardKillScore(Entity victim, int score, DamageSource source) {
      super.awardKillScore(victim, score, source);
      SharkLoot.dropKillTrophy(this, victim, source);
   }

   /** Fish for a feast, or an egg capsule, after which it gives birth to a land shark. */
   @Override
   protected boolean onRightClick(Player player) {
      boolean ate = SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), null, () -> {
         SharkFeeding.bonus(player, DwurdySharksModMobEffects.JAWS, 6000, 0);
         SharkFeeding.bonus(player, DwurdySharksModMobEffects.FRENZY, 6000, 2);
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, true, false));
      }, SoundEvents.RAVAGER_ATTACK);
      if (!ate) {
         SharkFeeding.feed(this, player, DwurdySharksModItems.EGG_CAPSULE.get(), "dwurdysharks:land_shark_achievement",
            () -> this.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FERTILIZED, 13000, 0, true, false)),
            SoundEvents.RAVAGER_ATTACK, SoundEvents.ZOMBIE_VILLAGER_CURE);
      }
      return true;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.TROPICAL_FISH_AMBIENT;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.ELDER_GUARDIAN_HURT_LAND;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.TROPICAL_FISH_DEATH;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return this.isDeadOrDying() ? DYING : Animations.swimOrLieOnLand(this, Animations.SWIM, Animations.SPRINT);
   }

   @Override
   public int animationBlendTicks() {
      return 2;
   }
}
