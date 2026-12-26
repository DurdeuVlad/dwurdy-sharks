package net.mcreator.sharks.entity;

import net.mcreator.sharks.entity.ai.BiteGoal;
import net.mcreator.sharks.entity.ai.HuntPreyGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.item.SharkBucketItem;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The pilot fish, which follows big sharks around. */
public class PilotFishEntity extends SmallFish {
   public PilotFishEntity(EntityType<PilotFishEntity> type, Level level) {
      super(type, level, 1);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.3, 3.0, 0.0, 16.0);
   }

   @Override
   public String defaultTexture() {
      return "pilotfish";
   }

   @Override
   protected float bodyScale() {
      return 1.0F;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.PILOT_FISH_TARGETS));
      // Follows its target the way a hunter does, but can never reach it.
      this.goalSelector.addGoal(15, new BiteGoal(this, 1.2, 0.0));
      OceanGoals.roam(this, 17);
      OceanGoals.watch(this, 19, 6.0F,
         ShrakEntity.class, TigerSharkEntity.class, MakoSharkEntity.class, BlueSharkEntity.class, NurseSharkEntity.class, Turtle.class,
         Dolphin.class);
      this.goalSelector.addGoal(26, new PanicGoal(this, 1.2));
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkBucketItem.pickUp(this, player, DwurdySharksModItems.PILOT_FISH_BUCKET.get());
      return true;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.COD_AMBIENT;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.COD_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.COD_DEATH;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrIdleSmall(this, state);
   }
}
