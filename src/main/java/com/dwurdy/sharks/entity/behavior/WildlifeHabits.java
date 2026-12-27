package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksItemTags;
import java.util.EnumSet;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/** What Minecraft's own sea animals make of ours: guardians and dolphins hunt some of them. */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public final class WildlifeHabits {
   private WildlifeHabits() {
   }

   @SubscribeEvent
   public static void onEntityJoin(EntityJoinLevelEvent event) {
      if (event.getLevel().isClientSide()) {
         return;
      }
      if (event.getEntity() instanceof Guardian guardian) {
         guardian.targetSelector.addGoal(2, new HuntOurAnimals(guardian, DwurdySharksEntityTypeTags.GUARDIAN_PREY, DwurdySharksConfig.GUARDIANS_HUNT_SHARKS::get));
      } else if (event.getEntity() instanceof Dolphin dolphin) {
         dolphin.targetSelector.addGoal(2, new HuntOurAnimals(dolphin, DwurdySharksEntityTypeTags.DOLPHIN_PREY, DwurdySharksConfig.DOLPHINS_HUNT_SARDINES::get));
         dolphin.goalSelector.addGoal(2, new DolphinSnackGoal(dolphin));
      }
   }

   /** The setting is asked every time, so a change needs no restart. */
   private static final class HuntOurAnimals extends NearestAttackableTargetGoal<LivingEntity> {
      private final BooleanSupplier setting;

      private HuntOurAnimals(Mob hunter, TagKey<EntityType<?>> prey, BooleanSupplier setting) {
         super(hunter, LivingEntity.class, 10, true, false, other -> other.getType().is(prey));
         this.setting = setting;
      }

      @Override
      public boolean canUse() {
         return this.setting.getAsBoolean() && super.canUse();
      }
   }

   /** Dolphins come for sardines that lie in the water. */
   private static final class DolphinSnackGoal extends Goal {
      private static final double SEARCH_SIDE = 16.0;
      private static final double REACH = 2.0;
      private static final int COOLDOWN_TICKS = 20;
      private static final int SEARCH_INTERVAL_TICKS = 10;
      private static final float HEALED = 2.0F;
      private static final double SNACK_FILLS = 4.0;
      private final Dolphin dolphin;
      private int hungryAt;
      /** Not Nearby.isTurnOf: a goal is asked every other tick, which may always be the wrong ones. */
      private int searchAt;
      @Nullable
      private ItemEntity snack;

      private DolphinSnackGoal(Dolphin dolphin) {
         this.dolphin = dolphin;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      @Override
      public boolean canUse() {
         if (this.dolphin.tickCount < Math.max(this.hungryAt, this.searchAt) || !DwurdySharksConfig.DOLPHINS_EAT_SARDINES.get() || Stomach.isFull(this.dolphin)) {
            return false;
         }
         this.searchAt = this.dolphin.tickCount + SEARCH_INTERVAL_TICKS;
         this.snack = Nearby.closest(this.dolphin, ItemEntity.class, SEARCH_SIDE, item -> item.getItem().is(DwurdySharksItemTags.DOLPHIN_SNACKS));
         return this.snack != null;
      }

      @Override
      public boolean canContinueToUse() {
         return this.snack != null && this.snack.isAlive() && !this.dolphin.getNavigation().isDone();
      }

      @Override
      public void start() {
         this.dolphin.getNavigation().moveTo(this.snack, 1.2);
         this.tick();
      }

      @Override
      public void stop() {
         this.snack = null;
      }

      @Override
      public void tick() {
         if (this.snack == null) {
            return;
         }
         this.dolphin.getLookControl().setLookAt(this.snack);
         if (this.dolphin.closerThan(this.snack, REACH)) {
            EatDroppedFood.eatOne(this.dolphin, this.snack);
            this.dolphin.heal(HEALED);
            if (Stomach.has(this.dolphin)) {
               Stomach.eat(this.dolphin, SNACK_FILLS);
            }
            this.hungryAt = this.dolphin.tickCount + COOLDOWN_TICKS;
            this.snack = null;
         }
      }
   }
}
