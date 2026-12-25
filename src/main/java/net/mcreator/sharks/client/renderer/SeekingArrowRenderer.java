package net.mcreator.sharks.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mcreator.sharks.client.model.ModelSeekingArrow;
import net.mcreator.sharks.entity.SeekingArrowEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class SeekingArrowRenderer extends EntityRenderer<SeekingArrowEntity, ArrowRenderState> {
   private static final Identifier TEXTURE = SharkGeoModel.entityTexture("seekingarrow");
   private final ModelSeekingArrow model;

   public SeekingArrowRenderer(Context context) {
      super(context);
      this.model = new ModelSeekingArrow(context.bakeLayer(ModelSeekingArrow.LAYER_LOCATION));
   }

   @Override
   public ArrowRenderState createRenderState() {
      return new ArrowRenderState();
   }

   @Override
   public void extractRenderState(SeekingArrowEntity entity, ArrowRenderState state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.xRot = entity.getXRot(partialTick);
      state.yRot = entity.getYRot(partialTick);
   }

   @Override
   public void submit(ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
      poseStack.pushPose();
      poseStack.mulPose(Axis.YP.rotationDegrees(state.yRot - 90.0F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F + state.xRot));
      collector.submitModel(this.model, state, poseStack, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
      poseStack.popPose();
      super.submit(state, poseStack, collector, camera);
   }
}
