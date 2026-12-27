package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.effect.RiptideCharges;
import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPlayersGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.SharkFeeding;
import com.dwurdy.sharks.entity.behavior.Sprint;
import com.dwurdy.sharks.entity.behavior.TailWhip;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** The thresher shark, which stuns its prey with its tail. Whoever feeds it can dash through the water a few times. */
public class ThresherSharkEntity extends SwimmingAnimal {
   private static final RawAnimation SWIM = Animations.loop("swim2");
   private static final double SPRINT_RANGE = 16.0;
   private final TailWhip whip = new TailWhip();

   public ThresherSharkEntity(EntityType<ThresherSharkEntity> type, Level level) {
      super(type, level, 2);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(0.9, 20.0, 7.0, 16.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
   }

   @Override
   public String defaultTexture() {
      return "thresher_shark";
   }

   @Override
   protected float bodyScale() {
      return 1.0F;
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
      this.targetSelector.addGoal(4, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.THRESHER_SHARK_PREY));
      this.targetSelector.addGoal(9, new HuntPlayersGoal(this));
      this.goalSelector.addGoal(10, new TemptGoal(this, 1.0, Ingredient.of(DwurdySharksModItems.FISH_BUCKET.get()), false));
      OceanGoals.watch(this, 12, 16.0F, WaterAnimal.class);
      OceanGoals.flee(this, 13, 16.0F, 16.0, 16.0, MegalodonEntity.class, ShrakEntity.class, AxodileEntity.class, Dolphin.class, RemoraEntity.class);
      OceanGoals.flee(this, 18, 64.0F, 16.0, 16.0, ElderGuardian.class);
      OceanGoals.flee(this, 19, 8.0F, 16.0, 16.0, TigerSharkEntity.class, MakoSharkEntity.class);
      OceanGoals.roam(this, 22);
   }

   @Override
   protected void behave() {
      super.behave();
      if (!this.whip.tick(this)) {
         Sprint.towardsTarget(this, SPRINT_RANGE);
      }
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkFeeding.feed(this, player, DwurdySharksModItems.FISH_BUCKET.get(), null, () -> {
         RiptideCharges.reward(player);
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, true, false));
      }, SoundEvents.FOX_BITE);
      return true;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return this.isInWaterOrBubble() ? SWIM : Animations.LAND;
   }
}
