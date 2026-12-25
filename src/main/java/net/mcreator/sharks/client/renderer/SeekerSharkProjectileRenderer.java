package net.mcreator.sharks.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mcreator.sharks.client.model.Modelunknown;
import net.mcreator.sharks.entity.SeekerSharkProjectileEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class SeekerSharkProjectileRenderer extends EntityRenderer<SeekerSharkProjectileEntity, ArrowRenderState> {
   private static final Identifier TEXTURE = SharkGeoModel.entityTexture("seekershark");
   private final Modelunknown model;

   public SeekerSharkProjectileRenderer(Context context) {
      super(context);
      this.model = new Modelunknown(context.bakeLayer(Modelunknown.LAYER_LOCATION));
   }

   @Override
   public ArrowRenderState createRenderState() {
      return new ArrowRenderState();
   }

   @Override
   public void extractRenderState(SeekerSharkProjectileEntity entity, ArrowRenderState state, float partialTick) {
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
