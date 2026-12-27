package com.dwurdy.sharks.client.renderer;

import com.dwurdy.sharks.client.model.SharkGeoModel;
import com.dwurdy.sharks.entity.HomingProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Draws a homing shot, pointing the way it flies. */
public class HomingProjectileRenderer extends EntityRenderer<HomingProjectile, ArrowRenderState> {
   private final Shape shape;
   private final Identifier texture;

   public HomingProjectileRenderer(Context context, ModelLayerLocation shape, String texture) {
      super(context);
      this.shape = new Shape(context.bakeLayer(shape));
      this.texture = SharkGeoModel.entityTexture(texture);
   }

   @Override
   public ArrowRenderState createRenderState() {
      return new ArrowRenderState();
   }

   @Override
   public void extractRenderState(HomingProjectile shot, ArrowRenderState look, float partialTick) {
      super.extractRenderState(shot, look, partialTick);
      look.xRot = shot.getXRot(partialTick);
      look.yRot = shot.getYRot(partialTick);
   }

   @Override
   public void submit(ArrowRenderState look, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
      pose.pushPose();
      pose.mulPose(Axis.YP.rotationDegrees(look.yRot - 90.0F));
      pose.mulPose(Axis.ZP.rotationDegrees(90.0F + look.xRot));
      collector.submitModel(this.shape, look, pose, this.texture, look.lightCoords, OverlayTexture.NO_OVERLAY, look.outlineColor, null);
      pose.popPose();
      super.submit(look, pose, collector, camera);
   }

   private static final class Shape extends EntityModel<ArrowRenderState> {
      private Shape(ModelPart root) {
         super(root);
      }
   }
}
