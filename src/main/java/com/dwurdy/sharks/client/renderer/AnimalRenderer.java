package com.dwurdy.sharks.client.renderer;

import com.dwurdy.sharks.client.model.AnimalModel;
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
   private float youngScale = YOUNG_SCALE;
   @Nullable
   private String famousName;
   private float famousScale;
   private boolean fallsOver = true;
   @Nullable
   private String head;

   /** @param model file name of the shape and its animations */
   public AnimalRenderer(Context context, String model) {
      super(context, new AnimalModel<>(model));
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

   /** @param texture how the young look, whatever texture their parents have */
   public AnimalRenderer<T> young(String texture) {
      ((AnimalModel<T>) this.getGeoModel()).drawYoungWith(texture);
      return this;
   }

   public AnimalRenderer<T> young(String texture, float scale) {
      this.youngScale = scale;
      return this.young(texture);
   }

   /** A single animal that is known by name: a name tag makes any of its kind look like it. */
   public AnimalRenderer<T> famous(String name, float scale) {
      this.famousName = name;
      this.famousScale = scale;
      return this;
   }

   public AnimalRenderer<T> famous(String name, float scale, String texture) {
      ((AnimalModel<T>) this.getGeoModel()).drawNamedWith(name, texture);
      return this.famous(name, scale);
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
      float size = animal.isBaby() ? this.scale * this.youngScale : this.scale;
      boolean famous = this.famousName != null && animal.hasCustomName() && animal.getCustomName().getString().equals(this.famousName);
      look.addGeckolibData(SCALE, famous ? size * this.famousScale : size);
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
