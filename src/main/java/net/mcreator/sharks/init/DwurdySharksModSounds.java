package net.mcreator.sharks.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class DwurdySharksModSounds {
   public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, "dwurdysharks");
   public static final RegistryObject<SoundEvent> AXODILE_BITE = REGISTRY.register(
      "axodile.bite", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("dwurdysharks", "axodile.bite"))
   );
   public static final RegistryObject<SoundEvent> SHARK_CHOMP = REGISTRY.register(
      "shark.chomp", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("dwurdysharks", "shark.chomp"))
   );
   public static final RegistryObject<SoundEvent> SQUEAK = REGISTRY.register(
      "squeak", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("dwurdysharks", "squeak"))
   );
   public static final RegistryObject<SoundEvent> CLUB_HIT = REGISTRY.register(
      "club_hit", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("dwurdysharks", "club_hit"))
   );
}
