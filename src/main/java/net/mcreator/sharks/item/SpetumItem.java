package net.mcreator.sharks.item;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import java.util.function.Consumer;
import net.mcreator.sharks.client.renderer.SharkItemRenderer;
import net.mcreator.sharks.procedures.SpetumLivingEntityIsHitWithItemProcedure;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;

public class SpetumItem extends Item implements GeoItem {
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("1");
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public SpetumItem(Properties properties) {
      super(
         properties
            .durability(750)
            .rarity(Rarity.UNCOMMON)
            .enchantable(15)
            .component(DataComponents.WEAPON, new Weapon(1))
            .attributes(
               ItemAttributeModifiers.builder()
                  .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 8.0, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                  .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                  .build()
            )
      );
   }

   @Override
   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return false;
   }

   @Override
   public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
      consumer.accept(SharkItemRenderer.provider("spetum", "item/spetum"));
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      data.add(new AnimationController<>("idleController", 0, event -> event.setAndContinue(IDLE)));
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack itemstack) {
      return ItemUseAnimation.TRIDENT;
   }

   @Override
   public void hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
      SpetumLivingEntityIsHitWithItemProcedure.execute(entity.level(), entity, sourceentity);
   }
}
