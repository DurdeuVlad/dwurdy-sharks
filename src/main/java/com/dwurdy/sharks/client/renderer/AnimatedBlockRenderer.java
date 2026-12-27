package com.dwurdy.sharks.client.renderer;

import com.dwurdy.sharks.block.AnimatedBlockEntity;
import com.dwurdy.sharks.client.model.FixedModel;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/** Draws the mines and the plush. */
public class AnimatedBlockRenderer extends GeoBlockRenderer<AnimatedBlockEntity> {
   public AnimatedBlockRenderer(String model, String texture) {
      super(new FixedModel<>(model, "block/" + texture));
   }

   @Override
   public RenderType getRenderType(AnimatedBlockEntity block, ResourceLocation texture, @Nullable MultiBufferSource buffers, float partialTick) {
      return RenderType.entityTranslucent(texture);
   }
}
