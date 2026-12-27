package com.dwurdy.sharks.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * How one animal looks right now: its texture and the animation it plays.
 *
 * <p>The server asks for an animation by name through a synced slot. Each side picks the name up at the start of its
 * next tick and clears the slot, so asking for the same animation again starts it again.
 */
public final class AnimalVisuals {
   /** Name that ends the requested animation and hands over to the movement animations. */
   public static final String REST = "empty";
   private static final String NOTHING_REQUESTED = "undefined";
   private static final String TEXTURE_KEY = "Texture";
   private static final RawAnimation BITE = RawAnimation.begin().thenPlay("bite");
   private static final long BITE_TICKS = 7L;

   private final LivingEntity entity;
   private final OceanAnimal animal;
   private final Slots slots;
   private final AnimatableInstanceCache cache;
   private String requested = REST;
   private String played = REST;
   private boolean biting;
   private long bitingSince;
   private int restAtTick = -1;

   public <T extends LivingEntity & OceanAnimal> AnimalVisuals(T animal, Slots slots) {
      this.entity = animal;
      this.animal = animal;
      this.slots = slots;
      this.cache = GeckoLibUtil.createInstanceCache(animal);
   }

   /** Call first in {@code tick()}, on both sides. */
   public void tick() {
      if (this.restAtTick >= 0 && this.entity.tickCount >= this.restAtTick) {
         this.play(REST);
      }

      String asked = this.entity.getEntityData().get(this.slots.animation);
      if (!asked.equals(NOTHING_REQUESTED)) {
         this.entity.getEntityData().set(this.slots.animation, NOTHING_REQUESTED);
         this.requested = asked;
      }
   }

   public void play(String animation) {
      this.restAtTick = -1;
      // Already at rest: asking again every tick would only produce entity data packets.
      if (animation.equals(REST) && this.requested.equals(REST) && this.entity.getEntityData().get(this.slots.animation).equals(NOTHING_REQUESTED)) {
         return;
      }
      this.entity.getEntityData().set(this.slots.animation, animation);
   }

   /** Plays {@code animation} and goes back to the movement animations after {@code ticks}. */
   public void playFor(String animation, int ticks) {
      this.play(animation);
      this.restAtTick = this.entity.tickCount + ticks;
   }

   public String texture() {
      return this.entity.getEntityData().get(this.slots.texture);
   }

   public void setTexture(String texture) {
      this.entity.getEntityData().set(this.slots.texture, texture);
   }

   public void save(CompoundTag tag) {
      tag.putString(TEXTURE_KEY, this.texture());
   }

   public void load(CompoundTag tag) {
      if (tag.contains(TEXTURE_KEY)) {
         this.setTexture(tag.getString(TEXTURE_KEY));
      }
   }

   AnimatableInstanceCache cache() {
      return this.cache;
   }

   void registerControllers(ControllerRegistrar controllers) {
      int blendTicks = this.animal.animationBlendTicks();
      controllers.add(new AnimationController<>(this.animal, "movement", blendTicks, this::move));
      if (this.animal.hasBiteAnimation()) {
         controllers.add(new AnimationController<>(this.animal, "attacking", blendTicks, this::bite));
      }
      controllers.add(new AnimationController<>(this.animal, "procedure", blendTicks, this::playRequested));
   }

   private PlayState move(AnimationState<OceanAnimal> state) {
      return this.requested.equals(REST) ? state.setAndContinue(this.animal.movementAnimation(state)) : PlayState.STOP;
   }

   private PlayState bite(AnimationState<OceanAnimal> state) {
      long now = this.entity.level().getGameTime();
      if (this.entity.getAttackAnim(state.getPartialTick()) > 0.0F && !this.biting) {
         this.biting = true;
         this.bitingSince = now;
      }

      if (this.biting && this.bitingSince + BITE_TICKS <= now) {
         this.biting = false;
      }

      if (this.biting && state.getController().getAnimationState() == State.STOPPED) {
         state.getController().forceAnimationReset();
         return state.setAndContinue(BITE);
      }
      return PlayState.CONTINUE;
   }

   private PlayState playRequested(AnimationState<OceanAnimal> state) {
      if (this.requested.equals(REST)) {
         this.played = REST;
         return PlayState.STOP;
      }

      AnimationController<OceanAnimal> controller = state.getController();
      boolean isNew = !this.requested.equals(this.played);
      if (isNew || controller.getAnimationState() == State.STOPPED) {
         if (isNew) {
            controller.forceAnimationReset();
         }
         controller.setAnimation(RawAnimation.begin().thenPlay(this.requested));
         if (controller.getAnimationState() == State.STOPPED) {
            this.requested = REST;
            controller.forceAnimationReset();
         }
      }
      this.played = this.requested;
      return PlayState.CONTINUE;
   }

   /**
    * The synced slots every animal has. Order and number are part of the network format: a client on another 1.x
    * version reads them by position, so {@code shooting} stays although nothing reads it.
    */
   public record Slots(EntityDataAccessor<Boolean> shooting, EntityDataAccessor<String> animation, EntityDataAccessor<String> texture) {
      public void define(SynchedEntityData data, String defaultTexture) {
         data.define(this.shooting, false);
         data.define(this.animation, NOTHING_REQUESTED);
         data.define(this.texture, defaultTexture);
      }
   }
}
