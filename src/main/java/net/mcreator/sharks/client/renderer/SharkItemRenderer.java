package net.mcreator.sharks.client.renderer;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/** Draws the items that show a 3D GeckoLib model in the hand and the inventory. */
public class SharkItemRenderer<T extends Item & GeoAnimatable> extends GeoItemRenderer<T> {
   private SharkItemRenderer(String asset, String texture) {
      super(SharkGeoModel.fixed(asset, texture));
   }

   public static GeoRenderProvider provider(String asset, String texture) {
      return new GeoRenderProvider() {
         private GeoItemRenderer<?> renderer;

         @Override
         public GeoItemRenderer<?> getGeoItemRenderer() {
            if (this.renderer == null) {
               this.renderer = new SharkItemRenderer<>(asset, texture);
            }
            return this.renderer;
         }
      };
   }

   @Override
   public RenderType getRenderType(GeoRenderState renderState, Identifier texture) {
      return RenderTypes.entityTranslucent(texture);
   }
}
