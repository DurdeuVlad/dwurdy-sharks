package net.mcreator.sharks.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.mcreator.sharks.client.model.ModelJaggedArmorJava;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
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
      event.registerItem(new JaggedArmor(model -> Map.of("head", model.bipedHead)), DwurdySharksModItems.JAGGED_HELMET.get());
      event.registerItem(new JaggedArmor(model -> Map.of("body", model.bipedBody, "left_arm", model.bipedLeftArm, "right_arm", model.bipedRightArm)),
         DwurdySharksModItems.JAGGED_CHESTPLATE.get());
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

   /** Shows some parts of the jagged armour's own model in place of Minecraft's armour. */
   private static final class JaggedArmor implements IClientItemExtensions {
      private static final List<String> PARTS = List.of("head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg");
      private final Function<ModelJaggedArmorJava<?>, Map<String, ModelPart>> shown;
      // Baking the model on every frame made worn armour expensive to draw.
      @Nullable
      private HumanoidModel<LivingEntity> model;

      private JaggedArmor(Function<ModelJaggedArmorJava<?>, Map<String, ModelPart>> shown) {
         this.shown = shown;
      }

      @Override
      public HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
         if (this.model == null) {
            this.model = this.bake();
         }
         this.model.crouching = living.isShiftKeyDown();
         this.model.riding = original.riding;
         this.model.young = living.isBaby();
         return this.model;
      }

      private HumanoidModel<LivingEntity> bake() {
         Map<String, ModelPart> parts = new HashMap<>();
         PARTS.forEach(name -> parts.put(name, new ModelPart(List.of(), Map.of())));
         parts.putAll(this.shown.apply(new ModelJaggedArmorJava<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelJaggedArmorJava.LAYER_LOCATION))));
         return new HumanoidModel<>(new ModelPart(List.of(), parts));
      }
   }
}
