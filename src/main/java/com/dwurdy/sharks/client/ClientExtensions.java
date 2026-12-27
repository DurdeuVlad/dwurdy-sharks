package com.dwurdy.sharks.client;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.client.model.ModelShapes;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** How our effects, armour and bow are shown. */
@EventBusSubscriber(modid = DwurdySharksMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientExtensions {
   public static final IClientMobEffectExtensions HIDDEN_EFFECT = new HiddenEffect();
   public static final IClientItemExtensions JAGGED_ARMOR = new JaggedArmor();

   private ClientExtensions() {
   }

   /** The maelstrom bow bends while it is drawn. */
   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(() -> {
         ItemProperties.register(DwurdySharksModItems.MAELSTROM_BOW.get(), new ResourceLocation("pull"), (bow, level, user, seed) ->
            user == null || user.getUseItem() != bow ? 0.0F : (bow.getUseDuration() - user.getUseItemRemainingTicks()) / 20.0F);
         ItemProperties.register(DwurdySharksModItems.MAELSTROM_BOW.get(), new ResourceLocation("pulling"), (bow, level, user, seed) ->
            user != null && user.isUsingItem() && user.getUseItem() == bow ? 1.0F : 0.0F);
      });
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

   /** The jagged helmet and chestplate have a shape of their own. Minecraft copies the pose onto it and shows the parts of the worn piece. */
   private static final class JaggedArmor implements IClientItemExtensions {
      // Baking the model on every frame made worn armour expensive to draw.
      @Nullable
      private HumanoidModel<LivingEntity> model;

      @Override
      public HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
         if (slot != EquipmentSlot.HEAD && slot != EquipmentSlot.CHEST) {
            return original;
         }
         if (this.model == null) {
            this.model = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelShapes.JAGGED_ARMOR));
         }
         return this.model;
      }
   }
}
