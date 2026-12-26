package net.mcreator.sharks.client;

import javax.annotation.Nullable;
import net.mcreator.sharks.client.model.ModelShapes;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** How our effects and armour are shown. */
@EventBusSubscriber(modid = "dwurdysharks", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientExtensions {
   private ClientExtensions() {
   }

   @SubscribeEvent
   public static void register(RegisterClientExtensionsEvent event) {
      event.registerMobEffect(new HiddenEffect(), DwurdySharksModMobEffects.DETACHED.get(), DwurdySharksModMobEffects.DRYOUT_EFFECT.get(),
         DwurdySharksModMobEffects.FERTILIZED.get(), DwurdySharksModMobEffects.PREY.get());
      event.registerItem(new JaggedArmor(), DwurdySharksModItems.JAGGED_HELMET.get(), DwurdySharksModItems.JAGGED_CHESTPLATE.get());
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

   /** The jagged armour has a shape of its own. Minecraft copies the pose onto it and shows the parts of the worn piece. */
   private static final class JaggedArmor implements IClientItemExtensions {
      // Baking the model on every frame made worn armour expensive to draw.
      @Nullable
      private HumanoidModel<LivingEntity> model;

      @Override
      public HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
         if (this.model == null) {
            this.model = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelShapes.JAGGED_ARMOR));
         }
         return this.model;
      }
   }
}
