package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPlayersGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.Sprint;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.item.SharkBucketItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** The sawshark, a small bottom dweller that fits into a bucket. */
public class SawsharkEntity extends SwimmingAnimal {
   private static final double SPRINT_RANGE = 16.0;

   public SawsharkEntity(EntityType<SawsharkEntity> type, Level level) {
      super(type, level, 1);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.9, 15.0, 8.0, 16.0);
   }

   @Override
   public String defaultTexture() {
      return "sawshark";
   }

   @Override
   protected float bodyScale() {
      return 0.85F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new BiteGoal(this, 1.2));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      OceanGoals.roam(this, 3);
      this.targetSelector.addGoal(4, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.SAWSHARK_PREY));
      this.targetSelector.addGoal(5, new HuntPlayersGoal(this));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
      OceanGoals.watch(this, 7, 16.0F, WaterAnimal.class);
      OceanGoals.flee(this, 8, 32.0F, 1.0, 1.2, MegalodonEntity.class);
      OceanGoals.flee(this, 9, 16.0F, 1.0, 1.2,
         Dolphin.class, ShrakEntity.class, TigerSharkEntity.class, MakoSharkEntity.class, RemoraEntity.class, Drowned.class,
         AxodileEntity.class);
   }

   @Override
   protected void behave() {
      super.behave();
      Sprint.towardsTarget(this, SPRINT_RANGE);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkBucketItem.pickUp(this, player, DwurdySharksModItems.SAWSHARK_BUCKET.get());
      return true;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrIdle(this, state, Animations.WALK);
   }
}
