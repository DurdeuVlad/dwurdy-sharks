package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Bolt;
import com.dwurdy.sharks.entity.behavior.Dryout;
import com.dwurdy.sharks.entity.behavior.FilterKrill;
import com.dwurdy.sharks.entity.behavior.SharkFeeding;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** The megamouth shark, a filter feeder that rises from the deep at night. Whoever feeds it can swallow like it for a while. */
public class MegamouthSharkEntity extends SwimmingAnimal {
   public MegamouthSharkEntity(EntityType<MegamouthSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.8, 50.0, 0.0, 32.0).add(Attributes.KNOCKBACK_RESISTANCE, 2.0);
   }

   @Override
   public String defaultTexture() {
      return "megamouth";
   }

   @Override
   protected float bodyScale() {
      return 1.75F;
   }

   @Override
   protected double riderHeight() {
      return 0.5;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.KRILL_BUCKET.get()), false));
      this.targetSelector.addGoal(2, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.MEGAMOUTH_SHARK_PREY));
      OceanGoals.flee(this, 4, 32.0F, 1.0, 1.2, MegalodonEntity.class);
      OceanGoals.flee(this, 5, 16.0F, 1.0, 1.2, RemoraEntity.class, CookiecutterSharkEntity.class);
      OceanGoals.roam(this, 7);
      this.goalSelector.addGoal(8, new PanicGoal(this, 1.2));
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
      FilterKrill.tick(this);
      BoatRamming.tick(this);
   }

   @Override
   protected void reactToHit() {
      Bolt.start(this, "sprint", 1);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkFeeding.feed(this, player, DwurdySharksModItems.KRILL_BUCKET.get(), null, () -> {
         SharkFeeding.bonus(player, DwurdySharksModMobEffects.MEGA_MOUTH.get(), 6000, 0);
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, true, false));
      }, SoundEvents.PANDA_BITE);
      return true;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrLieOnLand(this, Animations.SWIM, Animations.SPRINT);
   }

   @Override
   public boolean hasBiteAnimation() {
      return false;
   }
}
