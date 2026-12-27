package com.dwurdy.sharks.entity.behavior;

import javax.annotation.Nullable;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksEntityTypeTags;
import com.dwurdy.sharks.init.DwurdySharksModEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

/** The damage of sharks as set in the config. */
public final class BiteDamage {
   private static final ResourceKey<DamageType> MEGALODON_BITE = ResourceKey.create(
      Registries.DAMAGE_TYPE, new ResourceLocation("dwurdysharks", "megalodon_bite"));

   private BiteDamage() {
   }

   /** Replaces the megalodon's bite by one that armor does not stop, if the settings say so. Runs before the hit counts. */
   public static void ignoreArmor(LivingAttackEvent event) {
      Entity shark = biter(event.getSource());
      if (shark == null || shark.getType() != DwurdySharksModEntities.MEGALODON.get() || !DwurdySharksConfig.MEGALODON_ARMOR_BYPASS.get()) {
         return;
      }
      event.setCanceled(true);
      DamageSource bite = new DamageSource(
         event.getEntity().level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(MEGALODON_BITE), shark, shark);
      event.getEntity().hurt(bite, megalodonDamage(shark));
   }

   /** The configured damage. Only this later event can change the amount. */
   public static void scale(LivingHurtEvent event) {
      Entity shark = biter(event.getSource());
      if (shark == null) {
         return;
      }
      event.setAmount(shark.getType() == DwurdySharksModEntities.MEGALODON.get()
         ? megalodonDamage(shark)
         : event.getAmount() * (float)DwurdySharksConfig.damageMultiplier(shark.getType()));
   }

   private static float megalodonDamage(Entity megalodon) {
      return (float)(DwurdySharksConfig.MEGALODON_DAMAGE.get() * DwurdySharksConfig.damageMultiplier(megalodon.getType()));
   }

   /** The shark behind the damage, or null if there is none or the damage is already final. */
   @Nullable
   private static Entity biter(DamageSource source) {
      Entity attacker = source.getEntity();
      return attacker != null && attacker.getType().is(DwurdySharksEntityTypeTags.SHARKS) && !source.is(MEGALODON_BITE) ? attacker : null;
   }
}
