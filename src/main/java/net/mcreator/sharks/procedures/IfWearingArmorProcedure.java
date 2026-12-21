package net.mcreator.sharks.procedures;

import java.util.Set;
import net.mcreator.sharks.entity.BarracudaEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;

/** Barracudas go for anything shiny: metal and diamond armour worn in the water draws them in. */
@EventBusSubscriber
public final class IfWearingArmorProcedure {
   private static final Set<ArmorMaterial> SHINY = Set.of(
      ArmorMaterials.CHAIN, ArmorMaterials.IRON, ArmorMaterials.GOLD, ArmorMaterials.DIAMOND, ArmorMaterials.NETHERITE);
   private static final int CHECK_INTERVAL_TICKS = 10;
   private static final double RANGE = 8.0;

   private IfWearingArmorProcedure() {
   }

   @SubscribeEvent
   public static void onEntityTick(LivingTickEvent event) {
      LivingEntity living = event.getEntity();
      if ((living.tickCount + living.getId()) % CHECK_INTERVAL_TICKS != 0
         || living.level().isClientSide()
         || !living.isInWaterOrBubble()
         || living instanceof Player player && (player.getAbilities().instabuild || player.isSpectator())
         || !wearsShinyArmor(living)) {
         return;
      }
      for (BarracudaEntity barracuda : living.level().getEntitiesOfClass(BarracudaEntity.class, living.getBoundingBox().inflate(RANGE))) {
         SharkAggroProcedure.considerTarget(barracuda, living);
      }
   }

   private static boolean wearsShinyArmor(LivingEntity living) {
      for (ItemStack piece : living.getArmorSlots()) {
         if (piece.getItem() instanceof ArmorItem armor && SHINY.contains(armor.getMaterial())) {
            return true;
         }
      }
      return false;
   }
}
