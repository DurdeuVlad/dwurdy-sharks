package net.mcreator.sharks.item;

import com.google.common.collect.Iterables;
import java.util.Collections;
import java.util.function.Consumer;
import java.util.List;
import java.util.Map;
import net.mcreator.sharks.client.model.ModelJaggedArmorJava;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.procedures.JaggedHelmetTickEventProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public abstract class JaggedItem extends ArmorItem {
   // 1.21.1 registers this material in Registries.ARMOR_MATERIAL; 1.20.1 armor materials are plain objects.
   // Values match the 1.21.1 material: defense 3/6/8/3, enchantability 50, toughness 2, knockback
   // resistance 0.1, turtle equip sound, repaired with axoscute, durability multiplier 33.
   public static final ArmorMaterial ARMOR_MATERIAL = new ArmorMaterial() {
      private static final int[] DURABILITY_PER_SLOT = new int[]{13, 15, 16, 11};
      private static final int[] DEFENSE_PER_SLOT = new int[]{3, 6, 8, 3};

      @Override
      public int getDurabilityForType(Type type) {
         return DURABILITY_PER_SLOT[type.getSlot().getIndex()] * 33;
      }

      @Override
      public int getDefenseForType(Type type) {
         return DEFENSE_PER_SLOT[type.getSlot().getIndex()];
      }

      @Override
      public int getEnchantmentValue() {
         return 50;
      }

      @Override
      public SoundEvent getEquipSound() {
         return SoundEvents.ARMOR_EQUIP_TURTLE;
      }

      @Override
      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)DwurdySharksModItems.AXOSCUTE.get())});
      }

      @Override
      public String getName() {
         // Armor textures resolve to dwurdysharks:textures/models/armor/jaggedarmor__layer_N.png.
         return "dwurdysharks:jaggedarmor_";
      }

      @Override
      public float getToughness() {
         return 2.0F;
      }

      @Override
      public float getKnockbackResistance() {
         return 0.1F;
      }
   };

   public JaggedItem(Type type, Properties properties) {
      super(ARMOR_MATERIAL, type, properties);
   }

   public static class Boots extends JaggedItem {
      public Boots() {
         super(Type.BOOTS, new Properties());
      }
   }

   public static class Chestplate extends JaggedItem {
      public Chestplate() {
         super(Type.CHESTPLATE, new Properties());
      }

      @Override
      public void initializeClient(Consumer<IClientItemExtensions> consumer) {
         consumer.accept(new IClientItemExtensions() {
            // Baking the layer on every frame made worn armour expensive to draw.
            private HumanoidModel model;

            @OnlyIn(Dist.CLIENT)
            public HumanoidModel getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel defaultModel) {
               if (this.model != null) {
                  return this.pose(this.model, living, defaultModel);
               }

               HumanoidModel armorModel = new HumanoidModel(
                  new ModelPart(
                     Collections.emptyList(),
                     Map.of(
                        "body",
                        (new ModelJaggedArmorJava(Minecraft.getInstance().getEntityModels().bakeLayer(ModelJaggedArmorJava.LAYER_LOCATION))).bipedBody,
                        "left_arm",
                        (new ModelJaggedArmorJava(Minecraft.getInstance().getEntityModels().bakeLayer(ModelJaggedArmorJava.LAYER_LOCATION))).bipedLeftArm,
                        "right_arm",
                        (new ModelJaggedArmorJava(Minecraft.getInstance().getEntityModels().bakeLayer(ModelJaggedArmorJava.LAYER_LOCATION))).bipedRightArm,
                        "head",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "hat",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "right_leg",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "left_leg",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap())
                     )
                  )
               );
               this.model = armorModel;
               return this.pose(armorModel, living, defaultModel);
            }

            private HumanoidModel pose(HumanoidModel armorModel, LivingEntity living, HumanoidModel defaultModel) {
               armorModel.crouching = living.isShiftKeyDown();
               armorModel.riding = defaultModel.riding;
               armorModel.young = living.isBaby();
               return armorModel;
            }
         });
      }
   }

   public static class Helmet extends JaggedItem {
      public Helmet() {
         super(Type.HELMET, new Properties());
      }

      @Override
      public void initializeClient(Consumer<IClientItemExtensions> consumer) {
         consumer.accept(new IClientItemExtensions() {
            // Baking the layer on every frame made worn armour expensive to draw.
            private HumanoidModel model;

            public HumanoidModel getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel defaultModel) {
               if (this.model != null) {
                  return this.pose(this.model, living, defaultModel);
               }

               HumanoidModel armorModel = new HumanoidModel(
                  new ModelPart(
                     Collections.emptyList(),
                     Map.of(
                        "head",
                        (new ModelJaggedArmorJava(Minecraft.getInstance().getEntityModels().bakeLayer(ModelJaggedArmorJava.LAYER_LOCATION))).bipedHead,
                        "hat",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "body",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "right_arm",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "left_arm",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "right_leg",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "left_leg",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap())
                     )
                  )
               );
               this.model = armorModel;
               return this.pose(armorModel, living, defaultModel);
            }

            private HumanoidModel pose(HumanoidModel armorModel, LivingEntity living, HumanoidModel defaultModel) {
               armorModel.crouching = living.isShiftKeyDown();
               armorModel.riding = defaultModel.riding;
               armorModel.young = living.isBaby();
               return armorModel;
            }
         });
      }

      public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
         super.inventoryTick(itemstack, world, entity, slot, selected);
         if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
            JaggedHelmetTickEventProcedure.execute(entity);
         }
      }
   }

   public static class Leggings extends JaggedItem {
      public Leggings() {
         super(Type.LEGGINGS, new Properties());
      }
   }
}
