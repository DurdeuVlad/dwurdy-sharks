package net.mcreator.sharks.item;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;
import java.util.function.Consumer;
import net.mcreator.sharks.client.renderer.SharkItemRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/** Block item drawn with the same GeckoLib model as the block it places. */
public class GeoBlockItem extends BlockItem implements GeoItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final String asset;
   private final String texture;

   public GeoBlockItem(Block block, Properties properties, String asset, String texture) {
      super(block, properties);
      this.asset = asset;
      this.texture = texture;
   }

   @Override
   public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
      consumer.accept(SharkItemRenderer.provider(this.asset, this.texture));
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
