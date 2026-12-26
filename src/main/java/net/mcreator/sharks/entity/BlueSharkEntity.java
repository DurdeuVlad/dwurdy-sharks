package net.mcreator.sharks.entity;

import net.mcreator.sharks.entity.ai.BiteGoal;
import net.mcreator.sharks.entity.ai.HuntPlayersGoal;
import net.mcreator.sharks.entity.ai.HuntPreyGoal;
import net.mcreator.sharks.entity.ai.OceanGoals;
import net.mcreator.sharks.entity.behavior.Bolt;
import net.mcreator.sharks.entity.behavior.SharkFeeding;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The blue shark, a shy hunter that calls its own kind for help. */
public class BlueSharkEntity extends SwimmingAnimal {
   public BlueSharkEntity(EntityType<BlueSharkEntity> type, Level level) {
      super(type, level, 3);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.9, 20.0, 7.0, 16.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
   }

   @Override
   public String defaultTexture() {
      return "blueshark";
   }

   @Override
   protected float bodyScale() {
      return 1.4F;
   }

   @Override
   protected double riderHeight() {
      return 0.5;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new BiteGoal(this, 15.0));
      this.goalSelector.addGoal(2, new PanicGoal(this, 1.2));
      this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(4, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.BLUE_SHARK_PREY));
      this.targetSelector.addGoal(9, new HuntPlayersGoal(this));
      this.goalSelector.addGoal(9, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.FISH_BUCKET.get()), false));
      OceanGoals.watch(this, 11, 16.0F, WaterAnimal.class);
      OceanGoals.flee(this, 12, 16.0F, 16.0, 16.0, MegalodonEntity.class);
      OceanGoals.flee(this, 13, 32.0F, 16.0, 16.0, ElderGuardian.class, Guardian.class);
      OceanGoals.flee(this, 15, 16.0F, 16.0, 16.0, ShrakEntity.class);
      OceanGoals.flee(this, 16, 8.0F, 16.0, 16.0, TigerSharkEntity.class, MakoSharkEntity.class);
      OceanGoals.flee(this, 18, 16.0F, 16.0, 16.0, AxodileEntity.class, Dolphin.class, RemoraEntity.class);
      OceanGoals.flee(this, 21, 32.0F, 1.0, 1.0, WaterAnimal.class);
      OceanGoals.roam(this, 22);
   }

   @Override
   protected void reactToHit() {
      Bolt.start(this, "sprint", 1);
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), "dwurdysharks:pleasure", () -> {
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, true, false));
      }, SoundEvents.FOX_BITE);
      return true;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrLieOnLand(this, Animations.WALK, Animations.SPRINT);
   }

   @Override
   public int animationBlendTicks() {
      return 2;
   }
}
