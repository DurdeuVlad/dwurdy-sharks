package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPlayersGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.Sprint;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** The goblin shark of the cold deep. Its bite is fierce, and at night it comes up to hunt. */
public class GoblinSharkEntity extends SwimmingAnimal {
   private static final double SPRINT_RANGE = 32.0;

   public GoblinSharkEntity(EntityType<GoblinSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.9, 30.0, 12.0, 32.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.25);
   }

   @Override
   public String defaultTexture() {
      return "goblinshark";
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
      this.goalSelector.addGoal(1, new BiteGoal(this, 1.2));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      OceanGoals.roam(this, 3);
      this.targetSelector.addGoal(4, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.GOBLIN_SHARK_PREY));
      this.targetSelector.addGoal(5, new HuntPlayersGoal(this));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
      OceanGoals.watch(this, 7, 16.0F, WaterAnimal.class);
      OceanGoals.flee(this, 8, 32.0F, 1.0, 1.2, MegalodonEntity.class);
      OceanGoals.flee(this, 9, 16.0F, 1.0, 1.2,
         Dolphin.class, ShrakEntity.class, TigerSharkEntity.class, MakoSharkEntity.class, RemoraEntity.class, AxodileEntity.class);
   }

   @Override
   protected void behave() {
      super.behave();
      Sprint.towardsTarget(this, SPRINT_RANGE);
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrIdle(this, state, Animations.WALK);
   }
}
