package net.mcreator.sharks.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mcreator.sharks.entity.HomingProjectile;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws a homing shot, pointing the way it flies. */
public class HomingProjectileRenderer extends EntityRenderer<HomingProjectile> {
   private final ModelPart shape;
   private final ResourceLocation texture;

   public HomingProjectileRenderer(Context context, ModelLayerLocation shape, String texture) {
      super(context);
      this.shape = context.bakeLayer(shape);
      this.texture = ResourceLocation.fromNamespaceAndPath("dwurdysharks", "textures/entities/" + texture + ".png");
   }

   @Override
   public void render(HomingProjectile shot, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
      pose.pushPose();
      pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, shot.yRotO, shot.getYRot()) - 90.0F));
      pose.mulPose(Axis.ZP.rotationDegrees(90.0F + Mth.lerp(partialTick, shot.xRotO, shot.getXRot())));
      this.shape.render(pose, buffers.getBuffer(RenderType.entityCutout(this.texture)), light, OverlayTexture.NO_OVERLAY);
      pose.popPose();
      super.render(shot, yaw, partialTick, pose, buffers, light);
   }

   @Override
   public ResourceLocation getTextureLocation(HomingProjectile shot) {
      return this.texture;
   }
}
