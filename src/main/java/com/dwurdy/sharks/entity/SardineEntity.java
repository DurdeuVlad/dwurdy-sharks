package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.behavior.SchoolSwimming;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.item.SharkBucketItem;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** The sardine. It has no will of its own: {@link SchoolSwimming} keeps it with the others. */
public class SardineEntity extends SmallFish {
   private final SchoolSwimming school = new SchoolSwimming(this);

   public SardineEntity(EntityType<SardineEntity> type, Level level) {
      super(type, level, 1);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.walker(0.5, 3.0, 0.0, 16.0).add(ForgeMod.SWIM_SPEED.get(), 1.0);
   }

   @Override
   public String defaultTexture() {
      return "sardine";
   }

   @Override
   protected float bodyScale() {
      return 1.0F;
   }

   @Override
   protected void behave() {
      super.behave();
      if (!this.isNoAi()) {
         this.school.tick();
      }
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkBucketItem.pickUp(this, player, DwurdySharksModItems.SARDINE_BUCKET.get());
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
