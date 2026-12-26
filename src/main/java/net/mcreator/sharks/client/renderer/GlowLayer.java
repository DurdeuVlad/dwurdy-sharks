package net.mcreator.sharks.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.mcreator.sharks.entity.OceanAnimal;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** Draws an animal once more with a texture that glows in the dark. */
public class GlowLayer<T extends LivingEntity & OceanAnimal> extends GeoRenderLayer<T> {
   private final RenderType glow;

   public GlowLayer(AnimalRenderer<T> renderer, String texture) {
      super(renderer);
      this.glow = RenderType.eyes(ResourceLocation.fromNamespaceAndPath("dwurdysharks", "textures/entities/" + texture + ".png"));
   }

   @Override
   public void render(PoseStack pose, T animal, BakedGeoModel model, @Nullable RenderType type, MultiBufferSource buffers, @Nullable VertexConsumer buffer,
      float partialTick, int light, int overlay) {
      this.getRenderer().reRender(model, pose, buffers, animal, this.glow, buffers.getBuffer(this.glow), partialTick, light, OverlayTexture.NO_OVERLAY, -1);
   }
}
