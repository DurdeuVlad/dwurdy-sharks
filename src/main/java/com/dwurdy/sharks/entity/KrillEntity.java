package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.OceanGoals;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** Krill, food for the filter feeders. */
public class KrillEntity extends SmallFish {
   public KrillEntity(EntityType<KrillEntity> type, Level level) {
      super(type, level, 1);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.8, 2.0, 0.0, 16.0);
   }

   @Override
   public String defaultTexture() {
      return "krill";
   }

   @Override
   protected float bodyScale() {
      return 0.6F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(2, new TryFindWaterGoal(this));
      OceanGoals.roam(this, 3);
      this.goalSelector.addGoal(4, new PanicGoal(this, 1.2));
      OceanGoals.flee(this, 5, 6.0F, 1.0, 1.2, BaskingSharkEntity.class, NurseSharkEntity.class, LivingEntity.class);
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrIdleSmall(this, state);
   }
}
