package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.dwurdy.sharks.init.DwurdySharksModSounds;
import com.google.common.base.Suppliers;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/** The sound of a bite that hits. */
public record BiteSound(SoundEvent sound, float volume, float pitch) {
   private static final Supplier<Map<EntityType<?>, BiteSound>> BY_SPECIES = Suppliers.memoize(BiteSound::bySpecies);

   private static Map<EntityType<?>, BiteSound> bySpecies() {
      SoundEvent chomp = DwurdySharksModSounds.SHARK_CHOMP.get();
      SoundEvent snap = DwurdySharksModSounds.AXODILE_BITE.get();
      BiteSound small = new BiteSound(SoundEvents.FOX_BITE, 0.5F, 1.0F);
      // Minecraft plays a pitch below 0.5 as 0.5.
      BiteSound sleek = new BiteSound(SoundEvents.FOX_BITE, 0.5F, -1.0F);
      return Map.ofEntries(
         Map.entry(DwurdySharksModEntities.AXODILE.get(), new BiteSound(snap, 0.45F, 1.0F)),
         Map.entry(DwurdySharksModEntities.GREATER_AXODILE.get(), new BiteSound(snap, 0.6F, -1.0F)),
         Map.entry(DwurdySharksModEntities.BLACKTIP_REEF_SHARK.get(), small),
         Map.entry(DwurdySharksModEntities.BONNETHEAD_SHARK.get(), small),
         Map.entry(DwurdySharksModEntities.NURSE_SHARK.get(), small),
         Map.entry(DwurdySharksModEntities.LEOPARD_SHARK.get(), small),
         Map.entry(DwurdySharksModEntities.GOBLIN_SHARK.get(), new BiteSound(chomp, 0.7F, -0.1F)),
         Map.entry(DwurdySharksModEntities.SHARK_MINION.get(), new BiteSound(chomp, 0.7F, 3.0F)),
         Map.entry(DwurdySharksModEntities.BLUE_SHARK.get(), sleek),
         Map.entry(DwurdySharksModEntities.GREENLAND_SHARK.get(), sleek),
         Map.entry(DwurdySharksModEntities.BULL_SHARK.get(), new BiteSound(chomp, 0.7F, 1.1F)),
         Map.entry(DwurdySharksModEntities.MAKO_SHARK.get(), new BiteSound(chomp, 0.7F, 1.1F)),
         Map.entry(DwurdySharksModEntities.LAND_SHARK.get(), new BiteSound(chomp, 0.7F, 3.0F)),
         Map.entry(DwurdySharksModEntities.LEMON_SHARK.get(), new BiteSound(chomp, 0.7F, 2.0F)),
         Map.entry(DwurdySharksModEntities.WHITETIP_SHARK.get(), new BiteSound(chomp, 0.7F, 2.0F)),
         Map.entry(DwurdySharksModEntities.MEGALODON.get(), new BiteSound(chomp, 1.0F, -5.0F)),
         Map.entry(DwurdySharksModEntities.GREATWHITESHARK.get(), new BiteSound(chomp, 0.7F, -0.5F)),
         Map.entry(DwurdySharksModEntities.TIGER_SHARK.get(), new BiteSound(chomp, 0.7F, -0.1F)));
   }

   public static void play(LivingEntity attacker) {
      BiteSound bite = BY_SPECIES.get().get(attacker.getType());
      if (bite != null) {
         attacker.level().playSound(null, attacker.blockPosition(), bite.sound, SoundSource.NEUTRAL, bite.volume, bite.pitch);
      }
   }
}
