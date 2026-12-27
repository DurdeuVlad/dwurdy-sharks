package com.dwurdy.sharks.client.renderer;

import com.dwurdy.sharks.client.model.SharkGeoModel;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/** Draws items that have a model of their own, with see-through parts. */
public class TranslucentItemRenderer<T extends Item & GeoAnimatable> extends GeoItemRenderer<T> {
   private TranslucentItemRenderer(String model, String texture) {
      super(SharkGeoModel.fixed(model, texture));
   }

   /** Items ask for this before Minecraft can make a renderer, so it is made on first use. */
   public static GeoRenderProvider provider(String model, String texture) {
      return new GeoRenderProvider() {
         @Nullable
         private TranslucentItemRenderer<?> renderer;

         @Override
         public GeoItemRenderer<?> getGeoItemRenderer() {
            if (this.renderer == null) {
               this.renderer = new TranslucentItemRenderer<>(model, texture);
            }
            return this.renderer;
         }
      };
   }

   @Override
   public RenderType getRenderType(GeoRenderState look, Identifier texture) {
      return RenderTypes.entityTranslucent(texture);
   }
}
