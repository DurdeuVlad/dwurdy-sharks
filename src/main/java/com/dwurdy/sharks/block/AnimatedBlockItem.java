package com.dwurdy.sharks.block;

import com.dwurdy.sharks.client.renderer.TranslucentItemRenderer;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;
import java.util.function.Consumer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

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
   public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
      consumer.accept(TranslucentItemRenderer.provider(this.model, "block/" + this.texture));
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
