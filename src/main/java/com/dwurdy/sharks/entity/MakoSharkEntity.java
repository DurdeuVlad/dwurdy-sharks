package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPlayersGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Dryout;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.Nearby;
import com.dwurdy.sharks.entity.behavior.SharkFeeding;
import com.dwurdy.sharks.entity.behavior.SharkLoot;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** The mako, fastest of all. It sprints after barracudas. */
public class MakoSharkEntity extends SwimmingAnimal {
   private static final RawAnimation FALL = Animations.loop("fall");
   private static final int CHASE_INTERVAL_TICKS = 10;
   private static final double CHASE_SIDE = 24.0;

   public MakoSharkEntity(EntityType<MakoSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.75, 25.0, 10.0, 24.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
   }

   @Override
   public String defaultTexture() {
      return "mako";
   }

   @Override
   protected float bodyScale() {
      return 1.5F;
   }

   @Override
   protected double riderHeight() {
      return 0.5;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new BiteGoal(this, 15.0));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(3, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.MAKO_SHARK_PREY));
      this.targetSelector.addGoal(34, new HuntPlayersGoal(this));
      this.goalSelector.addGoal(34, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.FISH_BUCKET.get()), false));
      OceanGoals.watch(this, 36, 16.0F, WaterAnimal.class);
      OceanGoals.flee(this, 37, 16.0F, 16.0, 16.0, MegalodonEntity.class);
      OceanGoals.flee(this, 38, 32.0F, 16.0, 16.0, ElderGuardian.class);
      OceanGoals.flee(this, 39, 8.0F, 16.0, 16.0, ShrakEntity.class, TigerSharkEntity.class);
      OceanGoals.flee(this, 41, 16.0F, 16.0, 16.0, AxodileEntity.class, Dolphin.class, RemoraEntity.class);
      OceanGoals.flee(this, 44, 32.0F, 1.0, 1.0, WaterAnimal.class);
      OceanGoals.roam(this, 45);
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
      this.chaseBarracuda();
      EatDroppedFood.tick(this);
      BoatRamming.tick(this);
   }

   private void chaseBarracuda() {
      if (!Nearby.isTurnOf(this, CHASE_INTERVAL_TICKS) || !this.isInWaterOrBubble()) {
         return;
      }
      if (this.getTarget() instanceof BarracudaEntity barracuda && barracuda.isAlive()) {
         if (barracuda.getBoundingBox().intersects(Nearby.cube(this, CHASE_SIDE))) {
            this.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY.get(), 60, 2, true, false));
         } else {
            this.removeEffect(DwurdySharksModMobEffects.FRENZY.get());
         }
      }
      this.setAnimation(this.hasEffect(DwurdySharksModMobEffects.FRENZY.get()) ? "sprint" : AnimalVisuals.REST);
   }

   /** A wounded mako goes into a frenzy instead of only swimming faster. */
   @Override
   protected void reactToHit() {
      if (this.isInWaterOrBubble()) {
         this.setAnimation("sprint");
         this.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY.get(), 600, 2, true, false));
      }
   }

   @Override
   public void awardKillScore(Entity victim, int score, DamageSource source) {
      super.awardKillScore(victim, score, source);
      SharkLoot.dropKillTrophy(this, victim, source);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), null, () -> {
         SharkFeeding.bonus(player, DwurdySharksModMobEffects.FRENZY.get(), 6000, 2);
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, true, false));
      }, SoundEvents.FOX_BITE);
      return true;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      if (this.isInWaterOrBubble()) {
         return Animations.WALK;
      } else if (this.isSprinting()) {
         return Animations.SPRINT;
      }
      return this.onGround() ? Animations.LAND : FALL;
   }

   @Override
   public int animationBlendTicks() {
      return 2;
   }
}
