package net.mcreator.sharks.client;

import net.mcreator.sharks.client.model.ModelJaggedArmorJava;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Gives the jagged helmet and chestplate their fins. Leggings and boots use the vanilla shape. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class JaggedArmorExtensions {
   private JaggedArmorExtensions() {
   }

   @SubscribeEvent
   public static void register(RegisterClientExtensionsEvent event) {
      event.registerItem(new FinnedArmor(ModelJaggedArmorJava.HELMET), DwurdySharksModItems.JAGGED_HELMET.get());
      event.registerItem(new FinnedArmor(ModelJaggedArmorJava.CHESTPLATE), DwurdySharksModItems.JAGGED_CHESTPLATE.get());
   }

   private static final class FinnedArmor implements IClientItemExtensions {
      private final ModelLayerLocation layer;
      // Baking the layer on every frame made worn armour expensive to draw.
      private HumanoidModel<?> model;

      private FinnedArmor(ModelLayerLocation layer) {
         this.layer = layer;
      }

      @Override
      public Model getHumanoidArmorModel(ItemStack stack, LayerType layerType, Model original) {
         if (layerType != LayerType.HUMANOID) {
            return original;
         }
         if (this.model == null) {
            this.model = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(this.layer));
         }
         return this.model;
      }
   }
}
