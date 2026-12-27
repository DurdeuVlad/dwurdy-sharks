package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.entity.ai.BiteGoal;
import com.dwurdy.sharks.entity.ai.HuntPlayersGoal;
import com.dwurdy.sharks.entity.ai.HuntPreyGoal;
import com.dwurdy.sharks.entity.ai.OceanGoals;
import com.dwurdy.sharks.entity.behavior.Aggro;
import com.dwurdy.sharks.entity.behavior.BoatRamming;
import com.dwurdy.sharks.entity.behavior.Dryout;
import com.dwurdy.sharks.entity.behavior.EatDroppedFood;
import com.dwurdy.sharks.entity.behavior.Nearby;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import com.dwurdy.sharks.item.SharkBucketItem;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/** The barracuda. It bursts forward when prey, or a player it hunts, is near. */
public class BarracudaEntity extends SwimmingAnimal {
   private static final int BURST_INTERVAL_TICKS = 10;
   private static final int SHINY_INTERVAL_TICKS = 10;
   private static final double SHINY_RANGE = 8.0;
   private static final Set<Holder<ArmorMaterial>> SHINY = Set.of(
      ArmorMaterials.CHAIN, ArmorMaterials.IRON, ArmorMaterials.GOLD, ArmorMaterials.DIAMOND, ArmorMaterials.NETHERITE);
   private static final double FAR_SIDE = 16.0;
   private static final double MID_SIDE = 12.0;
   private static final double CLOSE_SIDE = 6.0;

   public BarracudaEntity(EntityType<BarracudaEntity> type, Level level) {
      super(type, level, 2);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return OceanAttributes.swimmer(1.25, 8.0, 6.0, 16.0);
   }

   @Override
   public String defaultTexture() {
      return "barracuda";
   }

   @Override
   protected float bodyScale() {
      return 1.2F;
   }

   @Override
   protected void registerGoals() {
      OceanGoals.flee(this, 1, 16.0F, 1.0, 1.0, MakoSharkEntity.class);
      this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(4, new BiteGoal(this, 1.0));
      this.targetSelector.addGoal(5, new HuntPreyGoal(this, DwurdySharksEntityTypeTags.BARRACUDA_PREY));
      this.targetSelector.addGoal(16, new HuntPlayersGoal(this));
      OceanGoals.flee(this, 16, 6.0F, 1.0, 1.2,
         AxodileEntity.class, BaskingSharkEntity.class, BlacktipReefSharkEntity.class, BlueSharkEntity.class, BonnetheadSharkEntity.class,
         BullSharkEntity.class, GreaterAxodileEntity.class, GreenlandSharkEntity.class, LandSharkEntity.class, LemonSharkEntity.class,
         MegalodonEntity.class, NurseSharkEntity.class, ShrakEntity.class, TigerSharkEntity.class, WhaleSharkEntity.class,
         WhitetipSharkEntity.class);
      OceanGoals.flee(this, 32, 6.0F, 1.0, 1.2, SeaLionEntity.class, ThresherSharkEntity.class);
      OceanGoals.roam(this, 34);
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
      this.moveOnLand();
      EatDroppedFood.tickPicky(this, food -> !food.is(DwurdySharksModItems.RAW_BARRACUDA.get()) && !food.is(DwurdySharksModItems.COOKED_BARRACUDA.get()));
      this.burstForward();
      this.spotShinyArmor();
      BoatRamming.tick(this);
   }

   private void moveOnLand() {
      if (!this.isInWaterOrBubble()) {
         this.setAnimation(this.hasEffect(DwurdySharksModMobEffects.FRENZY) && !this.isInWaterRainOrBubble() ? "sprint" : "land");
      }
   }

   private void burstForward() {
      if (!Nearby.isTurnOf(this, BURST_INTERVAL_TICKS) || !this.isInWaterOrBubble()) {
         return;
      }
      if (this.isExcited()) {
         this.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.FRENZY, 60, 2, true, false));
         this.setAnimation("sprint");
      } else {
         this.setAnimation(AnimalVisuals.REST);
         this.removeEffect(DwurdySharksModMobEffects.FRENZY);
      }
   }

   /** Three tags say what excites a barracuda from close by, from further away and from the edge of its sight. */
   private boolean isExcited() {
      Player victim = this.getTarget() instanceof Player player && !player.getAbilities().instabuild && player.isInWaterOrBubble() ? player : null;
      for (LivingEntity other : this.level().getEntitiesOfClass(LivingEntity.class, Nearby.cube(this, FAR_SIDE), other -> other != this)) {
         EntityType<?> type = other.getType();
         if (type.is(DwurdySharksEntityTypeTags.BARRACUDA_FRENZY_CLOSE)) {
            if (this.isWithin(other, CLOSE_SIDE)) {
               return true;
            }
         } else if (type.is(DwurdySharksEntityTypeTags.BARRACUDA_FRENZY_MID)) {
            if (this.isWithin(other, MID_SIDE)) {
               return true;
            }
         } else if (type.is(DwurdySharksEntityTypeTags.BARRACUDA_FRENZY_FAR)) {
            return true;
         }
         if (victim != null && other instanceof Player) {
            return true;
         }
      }
      return false;
   }

   /** Metal glitters under water. */
   private void spotShinyArmor() {
      if (Nearby.isTurnOf(this, SHINY_INTERVAL_TICKS)) {
         this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(SHINY_RANGE), BarracudaEntity::glitters)
            .forEach(victim -> Aggro.considerTarget(this, victim));
      }
   }

   private static boolean glitters(LivingEntity wearer) {
      if (!wearer.isInWaterOrBubble() || wearer instanceof Player player && (player.getAbilities().instabuild || player.isSpectator())) {
         return false;
      }
      for (ItemStack piece : wearer.getArmorSlots()) {
         if (piece.getItem() instanceof ArmorItem armor && SHINY.contains(armor.getMaterial())) {
            return true;
         }
      }
      return false;
   }

   private boolean isWithin(LivingEntity other, double side) {
      return other.getBoundingBox().intersects(Nearby.cube(this, side));
   }

   @Override
   protected boolean onRightClick(Player player) {
      SharkBucketItem.pickUp(this, player, DwurdySharksModItems.BARRACUDA_BUCKET.get());
      return true;
   }

   @Override
   public RawAnimation movementAnimation(AnimationState<?> state) {
      return Animations.swimOrIdle(this, state, Animations.SWIM);
   }
}
