package com.dwurdy.sharks.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DwurdySharksModSounds {
   public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, "dwurdysharks");
   public static final DeferredHolder<SoundEvent, SoundEvent> AXODILE_BITE = sound("axodile.bite");
   public static final DeferredHolder<SoundEvent, SoundEvent> SHARK_CHOMP = sound("shark.chomp");
   public static final DeferredHolder<SoundEvent, SoundEvent> SQUEAK = sound("squeak");
   public static final DeferredHolder<SoundEvent, SoundEvent> CLUB_HIT = sound("club_hit");
   public static final DeferredHolder<SoundEvent, SoundEvent> SEA_LION_AMBIENT = sound("sea_lion.ambient");
   public static final DeferredHolder<SoundEvent, SoundEvent> SEA_LION_HURT = sound("sea_lion.hurt");
   public static final DeferredHolder<SoundEvent, SoundEvent> SEA_LION_DEATH = sound("sea_lion.death");
   /** A greater axodile that comes down after a leap. */
   public static final DeferredHolder<SoundEvent, SoundEvent> LANDING_IMPACT = sound("landing_impact");

   private DwurdySharksModSounds() {
   }

   private static DeferredHolder<SoundEvent, SoundEvent> sound(String id) {
      return REGISTRY.register(id, SoundEvent::createVariableRangeEvent);
   }
}
