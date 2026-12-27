package com.dwurdy.sharks.item;

import com.dwurdy.sharks.client.renderer.TranslucentItemRenderer;
import com.dwurdy.sharks.effect.Wounds;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;

/** A long spear. What it does to its victims is in {@link Wounds#stabWithSpetum}. */
public class SpetumItem extends Item implements GeoItem {
   private static final int ENCHANTABILITY = 15;
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("1");
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public SpetumItem(Properties properties) {
      super(properties.durability(750).enchantable(ENCHANTABILITY).component(DataComponents.WEAPON, new Weapon(1)).rarity(Rarity.UNCOMMON).attributes(ItemAttributeModifiers.builder()
         .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 8.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .build()));
   }

   @Override
   public void hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
      Wounds.stabWithSpetum(victim, attacker);
   }

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack stack) {
      return ItemUseAnimation.TRIDENT;
   }

   @Override
   public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
      return false;
   }

   @Override
   public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
      consumer.accept(TranslucentItemRenderer.provider("spetum", "item/spetum"));
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>("idleController", 0, state -> state.setAndContinue(IDLE)));
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
