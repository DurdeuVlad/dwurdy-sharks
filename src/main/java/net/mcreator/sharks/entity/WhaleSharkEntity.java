package net.mcreator.sharks.entity;

import net.mcreator.sharks.entity.ai.HuntPreyGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.entity.behavior.BoatRamming;
import net.mcreator.sharks.entity.behavior.Bolt;
import net.mcreator.sharks.entity.behavior.Dryout;
import net.mcreator.sharks.entity.behavior.FilterKrill;
import net.mcreator.sharks.entity.behavior.SharkFeeding;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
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
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The whale shark, a peaceful filter feeder and the biggest living fish. */
public class WhaleSharkEntity extends SwimmingAnimal {
   public WhaleSharkEntity(EntityType<WhaleSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.0, 60.0, 0.0, 64.0).add(Attributes.KNOCKBACK_RESISTANCE, 5.0);
   }

   @Override
   public String defaultTexture() {
      return "whaleshark";
   }

   @Override
   protected float bodyScale() {
      return 2.5F;
   }

   @Override
   protected double riderHeight() {
      return 1.0;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.KRILL_ITEM.get()), false));
      this.targetSelector.addGoal(2, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.WHALE_SHARK_PREY));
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
         SharkFeeding.bonus(player, MobEffects.CONDUIT_POWER, 6000, 2);
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, true, false));
      }, SoundEvents.PANDA_BITE);
      return true;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.ELDER_GUARDIAN_HURT_LAND;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrLieOnLand(this, Animations.SWIM, Animations.SPRINT);
   }
}
