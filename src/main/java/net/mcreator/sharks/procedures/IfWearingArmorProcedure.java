package net.mcreator.sharks.procedures;

import java.util.Set;
import net.mcreator.sharks.entity.BarracudaEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent.Pre;

/** Barracudas go for anything shiny: metal and diamond armour worn in the water draws them in. */
@EventBusSubscriber
public final class IfWearingArmorProcedure {
   private static final Set<ResourceKey<EquipmentAsset>> SHINY = Set.of(
      EquipmentAssets.CHAINMAIL, EquipmentAssets.COPPER, EquipmentAssets.IRON, EquipmentAssets.GOLD, EquipmentAssets.DIAMOND, EquipmentAssets.NETHERITE);
   private static final int CHECK_INTERVAL_TICKS = 10;
   private static final double RANGE = 8.0;

   private IfWearingArmorProcedure() {
   }

   @SubscribeEvent
   public static void onEntityTick(Pre event) {
      if ((event.getEntity().tickCount + event.getEntity().getId()) % CHECK_INTERVAL_TICKS != 0
         || !(event.getEntity() instanceof LivingEntity living)
         || living.level().isClientSide()
         || !living.isInWater()
         || living instanceof Player player && (player.getAbilities().instabuild || player.isSpectator())
         || !wearsShinyArmor(living)) {
         return;
      }
      for (BarracudaEntity barracuda : living.level().getEntitiesOfClass(BarracudaEntity.class, living.getBoundingBox().inflate(RANGE))) {
         SharkAggroProcedure.considerTarget(barracuda, living);
      }
   }

   private static boolean wearsShinyArmor(LivingEntity living) {
      for (EquipmentSlot slot : EquipmentSlot.VALUES) {
         Equippable equippable = living.getItemBySlot(slot).get(DataComponents.EQUIPPABLE);
         if (equippable != null && equippable.slot() == slot && slot.isArmor() && equippable.assetId().filter(SHINY::contains).isPresent()) {
            return true;
         }
      }
      return false;
   }
}
