package com.dwurdy.sharks.block;

import com.dwurdy.sharks.client.renderer.TranslucentItemRenderer;
import java.util.function.Consumer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Shows an {@link AnimatedBlock} in the hand with the model it has in the world. */
public class AnimatedBlockItem extends BlockItem implements GeoItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final String model;
   private final String texture;

   /** @param model name of the model and animation files, {@code texture} a file name in {@code textures/block} */
   public AnimatedBlockItem(Block block, Item.Properties properties, String model, String texture) {
      super(block, properties);
      this.model = model;
      this.texture = texture;
   }

   @Override
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(TranslucentItemRenderer.provider(() -> this.model, () -> "block/" + this.texture));
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
