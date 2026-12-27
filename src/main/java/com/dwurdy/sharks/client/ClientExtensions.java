package com.dwurdy.sharks.client;

import com.dwurdy.sharks.client.model.ModelShapes;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** How our effects and armour are shown. */
@EventBusSubscriber(modid = "dwurdysharks", value = Dist.CLIENT)
public final class ClientExtensions {
   private ClientExtensions() {
   }

   @SubscribeEvent
   public static void register(RegisterClientExtensionsEvent event) {
      event.registerMobEffect(new HiddenEffect(), DwurdySharksModMobEffects.DETACHED.get(), DwurdySharksModMobEffects.DRYOUT_EFFECT.get(),
         DwurdySharksModMobEffects.FERTILIZED.get(), DwurdySharksModMobEffects.PREY.get());
      event.registerItem(new JaggedArmor(ModelShapes.JAGGED_HELMET), DwurdySharksModItems.JAGGED_HELMET.get());
      event.registerItem(new JaggedArmor(ModelShapes.JAGGED_CHESTPLATE), DwurdySharksModItems.JAGGED_CHESTPLATE.get());
   }

   /** For effects that are bookkeeping, not something the player should see. */
   private static final class HiddenEffect implements IClientMobEffectExtensions {
      @Override
      public boolean isVisibleInInventory(MobEffectInstance effect) {
         return false;
      }

      @Override
      public boolean isVisibleInGui(MobEffectInstance effect) {
         return false;
      }
   }

   /** The jagged armour has a shape of its own. Minecraft copies the pose onto it. */
   private static final class JaggedArmor implements IClientItemExtensions {
      private final ModelLayerLocation shape;
      // Baking the model on every frame made worn armour expensive to draw.
      @Nullable
      private HumanoidModel<?> model;

      private JaggedArmor(ModelLayerLocation shape) {
         this.shape = shape;
      }

      @Override
      public Model getHumanoidArmorModel(ItemStack stack, LayerType layer, Model original) {
         if (layer != LayerType.HUMANOID) {
            return original;
         }
         if (this.model == null) {
            this.model = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(this.shape));
         }
         return this.model;
      }
   }
}
