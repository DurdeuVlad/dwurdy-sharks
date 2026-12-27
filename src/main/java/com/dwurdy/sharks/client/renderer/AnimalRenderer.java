package com.dwurdy.sharks.client.renderer;

import com.dwurdy.sharks.client.model.SharkGeoModel;
import com.dwurdy.sharks.entity.OceanAnimal;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.builtin.TextureLayerGeoLayer;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Draws every animal of this mod. What differs between species is set where the renderers are registered. */
public class AnimalRenderer<T extends LivingEntity & OceanAnimal> extends GeoEntityRenderer<T, LivingEntityRenderState> {
   private static final DataTicket<Float> SCALE = DataTicket.create("dwurdysharks_visual_scale", Float.class);
   private static final float YOUNG_SCALE = 0.5F;
   private float scale = 1.0F;
   private boolean fallsOver = true;
   @Nullable
   private String head;

   /** @param model file name of the shape and its animations */
   public AnimalRenderer(Context context, String model) {
      super(context, new SharkGeoModel<>(model, animal -> SharkGeoModel.entityTexture(animal.getTexture())));
      this.shadowRadius = 0.5F;
   }

   /** @param part name of the part that turns to where the animal looks; without one the whole animal turns */
   public AnimalRenderer<T> head(String part) {
      this.head = part;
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
      this.withRenderLayer(renderer -> new TextureLayerGeoLayer<>(renderer, SharkGeoModel.entityTexture(texture), RenderTypes::eyes));
      return this;
   }

   /** Keeps the animal upright when it dies, for animals with a death animation of their own. */
   public AnimalRenderer<T> staysUprightInDeath() {
      this.fallsOver = false;
      return this;
   }

   @Override
   public void addRenderData(T animal, @Nullable Void relatedObject, LivingEntityRenderState look, float partialTick) {
      look.addGeckolibData(SCALE, animal.isBaby() ? this.scale * YOUNG_SCALE : this.scale);
   }

   @Override
   public void scaleModelForRender(RenderPassInfo<LivingEntityRenderState> pass, float widthScale, float heightScale) {
      float scale = pass.renderState().getOrDefaultGeckolibData(SCALE, 1.0F);
      super.scaleModelForRender(pass, widthScale * scale, heightScale * scale);
   }

   @Override
   public void adjustModelBonesForRender(RenderPassInfo<LivingEntityRenderState> pass, BoneSnapshots parts) {
      if (this.head != null) {
         LivingEntityRenderState look = pass.renderState();
         parts.ifPresent(this.head, head -> {
            head.setRotX(-look.xRot * Mth.DEG_TO_RAD);
            head.setRotY(-look.yRot * Mth.DEG_TO_RAD);
         });
      }
   }

   @Override
   protected float getDeathMaxRotation(GeoRenderState look) {
      return this.fallsOver ? super.getDeathMaxRotation(look) : 0.0F;
   }
}
