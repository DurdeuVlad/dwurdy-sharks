package com.dwurdy.sharks.item;

import com.dwurdy.sharks.client.renderer.TranslucentItemRenderer;
import com.dwurdy.sharks.effect.Wounds;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.function.Consumer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** A long spear. What it does to its victims is in {@link Wounds#stabWithSpetum}. */
public class SpetumItem extends Item implements GeoItem {
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("1");
   private final Multimap<Attribute, AttributeModifier> attributes = ImmutableMultimap.of(
      Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Item modifier", 8.0, AttributeModifier.Operation.ADDITION),
      Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Item modifier", -2.4, AttributeModifier.Operation.ADDITION));
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public SpetumItem() {
      super(new Properties().durability(750).rarity(Rarity.UNCOMMON));
   }

   @Override
   public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
      return slot == EquipmentSlot.MAINHAND ? this.attributes : super.getDefaultAttributeModifiers(slot);
   }

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
      stack.hurtAndBreak(1, attacker, broken -> broken.broadcastBreakEvent(EquipmentSlot.MAINHAND));
      Wounds.stabWithSpetum(victim, attacker);
      return true;
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.SPEAR;
   }

   @Override
   public int getEnchantmentValue() {
      return 15;
   }

   @Override
   public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
      return false;
   }

   @Override
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(TranslucentItemRenderer.provider(() -> "spetum", () -> "item/spetum"));
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>(this, "idleController", 0, state -> state.setAndContinue(IDLE)));
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
