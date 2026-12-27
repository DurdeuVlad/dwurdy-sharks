package com.dwurdy.sharks.client.renderer;

import com.dwurdy.sharks.block.AnimatedBlockEntity;
import com.dwurdy.sharks.client.model.SharkGeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Draws the mines and the plush. */
public class AnimatedBlockRenderer extends GeoBlockRenderer<AnimatedBlockEntity, BlockEntityRenderState> {
   public AnimatedBlockRenderer(BlockEntityRendererProvider.Context context, String model, String texture) {
      super(context, SharkGeoModel.fixed(model, "block/" + texture));
   }

   @Override
   public RenderType getRenderType(BlockEntityRenderState look, Identifier texture) {
      return RenderTypes.entityTranslucent(texture);
   }
}
