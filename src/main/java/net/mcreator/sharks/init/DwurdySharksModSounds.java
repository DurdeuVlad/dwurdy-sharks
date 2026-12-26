package net.mcreator.sharks.init;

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

   private DwurdySharksModSounds() {
   }

   private static DeferredHolder<SoundEvent, SoundEvent> sound(String id) {
      return REGISTRY.register(id, SoundEvent::createVariableRangeEvent);
   }
}
