package com.dwurdy.sharks.client.renderer;

import com.dwurdy.sharks.client.model.AnimalModel;
import com.dwurdy.sharks.entity.OceanAnimal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Draws every animal of this mod. What differs between species is set where the renderers are registered. */
public class AnimalRenderer<T extends LivingEntity & OceanAnimal> extends GeoEntityRenderer<T> {
   private static final float YOUNG_SCALE = 0.5F;
   private float scale = 1.0F;
   private boolean fallsOver = true;

   /** @param model file name of the shape and its animations */
   public AnimalRenderer(Context context, String model) {
      super(context, new AnimalModel<>(model));
      this.shadowRadius = 0.5F;
   }

   /** @param part name of the part that turns to where the animal looks; without one the whole animal turns */
   public AnimalRenderer<T> head(String part) {
      ((AnimalModel<T>) this.getGeoModel()).turnHead(part);
      return this;
   }

   public AnimalRenderer<T> shadow(float radius) {
      this.shadowRadius = radius;
      return this;
   }

   public AnimalRenderer<T> scale(float scale) {
      this.scale = scale;
      return this;
   }

   public AnimalRenderer<T> glow(String texture) {
      this.addRenderLayer(new GlowLayer<>(this, texture));
      return this;
   }

   /** Keeps the animal upright when it dies, for animals with a death animation of their own. */
   public AnimalRenderer<T> staysUprightInDeath() {
      this.fallsOver = false;
      return this;
   }

   @Override
   public RenderType getRenderType(T animal, ResourceLocation texture, @Nullable MultiBufferSource buffers, float partialTick) {
      return RenderType.entityCutoutNoCull(texture);
   }

   @Override
   public void preRender(PoseStack pose, T animal, BakedGeoModel model, @Nullable MultiBufferSource buffers, @Nullable VertexConsumer buffer,
      boolean isReRender, float partialTick, int light, int overlay, float red, float green, float blue, float alpha) {
      this.withScale(animal.isBaby() ? this.scale * YOUNG_SCALE : this.scale);
      super.preRender(pose, animal, model, buffers, buffer, isReRender, partialTick, light, overlay, red, green, blue, alpha);
   }

   @Override
   protected float getDeathMaxRotation(T animal) {
      return this.fallsOver ? super.getDeathMaxRotation(animal) : 0.0F;
   }
}
