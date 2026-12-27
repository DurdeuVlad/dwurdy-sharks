package com.dwurdy.sharks.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class DwurdySharksModSounds {
   public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, "dwurdysharks");
   public static final RegistryObject<SoundEvent> AXODILE_BITE = sound("axodile.bite");
   public static final RegistryObject<SoundEvent> SHARK_CHOMP = sound("shark.chomp");
   public static final RegistryObject<SoundEvent> SQUEAK = sound("squeak");
   public static final RegistryObject<SoundEvent> CLUB_HIT = sound("club_hit");

   private DwurdySharksModSounds() {
   }

   private static RegistryObject<SoundEvent> sound(String id) {
      return REGISTRY.register(id, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("dwurdysharks", id)));
   }
}
