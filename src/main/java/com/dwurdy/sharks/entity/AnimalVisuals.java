package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.utils.SharkAnimations;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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

   public void save(ValueOutput tag) {
      tag.putString(TEXTURE_KEY, this.texture());
   }

   public void load(ValueInput tag) {
      tag.getString(TEXTURE_KEY).ifPresent(this::setTexture);
   }

   AnimatableInstanceCache cache() {
      return this.cache;
   }

   void registerControllers(ControllerRegistrar controllers) {
      int blendTicks = this.animal.animationBlendTicks();
      controllers.add(new AnimationController<>("movement", blendTicks, this::move));
      if (this.animal.hasBiteAnimation()) {
         controllers.add(new AnimationController<>("attacking", blendTicks, this::bite));
      }
      controllers.add(new AnimationController<>("procedure", blendTicks, this::playRequested));
   }

   private PlayState move(AnimationTest<OceanAnimal> state) {
      return this.requested.equals(REST) ? state.setAndContinue(this.animal.movementAnimation(state)) : PlayState.STOP;
   }

   private PlayState bite(AnimationTest<OceanAnimal> state) {
      long now = this.entity.level().getGameTime();
      if (this.entity.getAttackAnim(state.renderState().getPartialTick()) > 0.0F && !this.biting) {
         this.biting = true;
         this.bitingSince = now;
      }

      if (this.biting && this.bitingSince + BITE_TICKS <= now) {
         this.biting = false;
      }

      if (this.biting && SharkAnimations.isStopped(state.controller())) {
         state.controller().reset();
         return state.setAndContinue(BITE);
      }
      return PlayState.CONTINUE;
   }

   private PlayState playRequested(AnimationTest<OceanAnimal> state) {
      if (this.requested.equals(REST)) {
         this.played = REST;
         return PlayState.STOP;
      }

      AnimationController<OceanAnimal> controller = state.controller();
      boolean isNew = !this.requested.equals(this.played);
      if (isNew || SharkAnimations.isStopped(controller)) {
         if (isNew) {
            controller.reset();
         }
         controller.setAnimation(RawAnimation.begin().thenPlay(this.requested));
         if (SharkAnimations.isStopped(controller)) {
            this.requested = REST;
            controller.reset();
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
      public void define(SynchedEntityData.Builder builder, String defaultTexture) {
         builder.define(this.shooting, false);
         builder.define(this.animation, NOTHING_REQUESTED);
         builder.define(this.texture, defaultTexture);
      }
   }
}
