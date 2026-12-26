package net.mcreator.sharks.procedures;

import java.util.List;
import java.util.Set;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class BleedingOnEffectActiveTickProcedure {
   public static final ResourceKey<DamageType> BLEEDING_DAMAGE =
      ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("dwurdysharks", "bleeding"));
   private static final Set<Item> CHAINMAIL = Set.of(
      Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS);
   private static final String DAMAGE_COOLDOWN_KEY = "dwurdysharks_bleed_until";

   private BleedingOnEffectActiveTickProcedure() {
   }

   public static void execute(LivingEntity entity) {
      if (!(entity.level() instanceof ServerLevel level) || !entity.isAlive()
         || entity instanceof Player player && (player.getAbilities().instabuild || player.isSpectator())
         || isWearingChainmail(entity) || !BleedingGlobalProcedure.canBleed(entity)) {
         return;
      }
      int scentRange = DwurdySharksConfig.BLOOD_SCENT_RANGE_BLOCKS.get();
      for (Mob mob : scentRange <= 0 ? List.<Mob>of() : level.getEntitiesOfClass(Mob.class, entity.getBoundingBox().inflate(scentRange),
         e -> e.is(DwurdySharksEntityTypeTags.SMELLS_BLOOD))) {
         if (!(mob instanceof TamableAnimal tamable && tamable.isTame())) {
            SharkAggroProcedure.considerTarget(mob, entity);
         }
      }
      if (EntityCooldown.tryStart(entity, DAMAGE_COOLDOWN_KEY, DwurdySharksConfig.ticks(DwurdySharksConfig.BLEEDING_INTERVAL_SECONDS))) {
         entity.hurt(bleedingDamage(level), DwurdySharksConfig.BLEEDING_DAMAGE_PER_HIT.get().floatValue());
      }
   }

   public static DamageSource bleedingDamage(ServerLevel level) {
      return new DamageSource(level.holderOrThrow(BLEEDING_DAMAGE));
   }

   private static boolean isWearingChainmail(LivingEntity entity) {
      for (EquipmentSlot slot : EquipmentSlot.VALUES) {
         if (slot.isArmor() && CHAINMAIL.contains(entity.getItemBySlot(slot).getItem())) {
            return true;
         }
      }
      return false;
   }
}
