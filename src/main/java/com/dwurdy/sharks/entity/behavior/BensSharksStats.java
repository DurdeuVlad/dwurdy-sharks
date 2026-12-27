package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.google.common.base.Suppliers;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.neoforged.neoforge.common.NeoForgeMod;

/** The health, armor, damage, speed and sight the animals of both mods have in Ben's Sharks 1.3.0, for those who prefer them. */
final class BensSharksStats {
   private static final Supplier<Map<EntityType<?>, Map<Holder<Attribute>, Double>>> BY_SPECIES = Suppliers.memoize(BensSharksStats::bySpecies);

   private BensSharksStats() {
   }

   private static Map<EntityType<?>, Map<Holder<Attribute>, Double>> bySpecies() {
      return Map.ofEntries(
         Map.entry(DwurdySharksModEntities.BASKING_SHARK.get(), Map.of(Attributes.MAX_HEALTH, 60.0)),
         Map.entry(DwurdySharksModEntities.AXODILE.get(), Map.of(Attributes.MAX_HEALTH, 30.0, Attributes.ARMOR, 7.0,
            Attributes.MOVEMENT_SPEED, 1.5, NeoForgeMod.SWIM_SPEED, 1.5)),
         Map.entry(DwurdySharksModEntities.GREENLAND_SHARK.get(), Map.of(Attributes.MAX_HEALTH, 50.0)),
         Map.entry(DwurdySharksModEntities.GREATWHITESHARK.get(), Map.of(Attributes.MAX_HEALTH, 50.0)),
         Map.entry(DwurdySharksModEntities.TIGER_SHARK.get(), Map.of(Attributes.MAX_HEALTH, 40.0, Attributes.FOLLOW_RANGE, 32.0)),
         Map.entry(DwurdySharksModEntities.LEMON_SHARK.get(), Map.of(Attributes.FOLLOW_RANGE, 32.0)),
         Map.entry(DwurdySharksModEntities.MEGALODON.get(), Map.of(Attributes.MAX_HEALTH, 170.0)),
         Map.entry(DwurdySharksModEntities.THALASSOGER.get(), Map.of(Attributes.MOVEMENT_SPEED, 0.24)),
         Map.entry(DwurdySharksModEntities.NURSE_SHARK.get(), Map.of(Attributes.ATTACK_DAMAGE, 7.0)),
         Map.entry(DwurdySharksModEntities.BULL_SHARK.get(), Map.of(Attributes.MAX_HEALTH, 30.0)),
         Map.entry(DwurdySharksModEntities.GREATER_AXODILE.get(), Map.of(Attributes.MAX_HEALTH, 50.0, Attributes.ARMOR, 17.0,
            Attributes.ATTACK_DAMAGE, 12.0, Attributes.FOLLOW_RANGE, 32.0, Attributes.KNOCKBACK_RESISTANCE, 0.8)),
         Map.entry(DwurdySharksModEntities.WHALE_SHARK.get(), Map.of(Attributes.MAX_HEALTH, 100.0)),
         Map.entry(DwurdySharksModEntities.LAND_SHARK.get(), Map.of(NeoForgeMod.SWIM_SPEED, 1.5, Attributes.FOLLOW_RANGE, 64.0)),
         Map.entry(DwurdySharksModEntities.MAKO_SHARK.get(), Map.of(Attributes.MAX_HEALTH, 30.0, Attributes.ATTACK_DAMAGE, 12.0,
            Attributes.MOVEMENT_SPEED, 1.8, NeoForgeMod.SWIM_SPEED, 1.8)));
   }

   /** Only swaps our value for theirs and back. A value someone set by command is left alone. */
   static void apply(LivingEntity animal) {
      Map<Holder<Attribute>, Double> theirs = BY_SPECIES.get().get(animal.getType());
      if (theirs == null) {
         return;
      }
      boolean wanted = DwurdySharksConfig.BENS_SHARKS_STATS.get();
      @SuppressWarnings("unchecked")
      AttributeSupplier ours = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>)animal.getType());
      theirs.forEach((attribute, theirValue) -> {
         AttributeInstance instance = animal.getAttribute(attribute);
         double ourValue = ours.getBaseValue(attribute);
         if (instance == null || instance.getBaseValue() != (wanted ? ourValue : theirValue)) {
            return;
         }
         float before = animal.getMaxHealth();
         instance.setBaseValue(wanted ? theirValue : ourValue);
         if (attribute.is(Attributes.MAX_HEALTH) && animal.isAlive()) {
            // A healthy animal stays healthy and a hurt one stays as hurt as it was.
            animal.setHealth(animal.getHealth() / before * animal.getMaxHealth());
         }
      });
   }
}
