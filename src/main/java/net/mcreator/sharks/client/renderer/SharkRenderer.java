package net.mcreator.sharks.client.renderer;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.builtin.TextureLayerGeoLayer;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.LivingEntity;

/** Draws every living creature of the mod; the species only differ in the settings below. */
public class SharkRenderer<T extends LivingEntity & GeoAnimatable> extends GeoEntityRenderer<T, LivingEntityRenderState> {
   private static final DataTicket<Float> VISUAL_SCALE = DataTicket.create("dwurdysharks_visual_scale", Float.class);
   private ToDoubleFunction<T> visualScale = entity -> 1.0;
   private float deathRotation = 90.0F;
   @Nullable
   private String headBone;

   public SharkRenderer(Context context, String asset, Function<T, String> texture) {
      super(context, new SharkGeoModel<>(asset, entity -> SharkGeoModel.entityTexture(texture.apply(entity))));
      this.shadowRadius = 0.5F;
   }

   public SharkRenderer<T> shadow(float radius) {
      this.shadowRadius = radius;
      return this;
   }

   /** Size that depends on the individual, for example pups and their parents. */
   public SharkRenderer<T> visualScale(ToDoubleFunction<T> scale) {
      this.visualScale = scale;
      return this;
   }

   /** Names the bone that follows where the creature looks. */
   public SharkRenderer<T> turnsHead(String bone) {
      this.headBone = bone;
      return this;
   }

   /** For creatures with their own death animation, which vanilla would otherwise roll on its side. */
   public SharkRenderer<T> staysUprightOnDeath() {
      this.deathRotation = 0.0F;
      return this;
   }

   /** Adds a layer that glows in the dark. */
   public SharkRenderer<T> glows(String texture) {
      this.withRenderLayer(renderer -> new TextureLayerGeoLayer<>(renderer, SharkGeoModel.entityTexture(texture), RenderTypes::eyes));
      return this;
   }

   @Override
   public void addRenderData(T animatable, @Nullable Void relatedObject, LivingEntityRenderState renderState, float partialTick) {
      renderState.addGeckolibData(VISUAL_SCALE, (float)this.visualScale.applyAsDouble(animatable));
   }

   @Override
   public void scaleModelForRender(RenderPassInfo<LivingEntityRenderState> renderPassInfo, float widthScale, float heightScale) {
      float scale = renderPassInfo.renderState().getOrDefaultGeckolibData(VISUAL_SCALE, 1.0F);
      super.scaleModelForRender(renderPassInfo, widthScale * scale, heightScale * scale);
   }

   @Override
   public void adjustModelBonesForRender(RenderPassInfo<LivingEntityRenderState> renderPassInfo, BoneSnapshots snapshots) {
      if (this.headBone != null) {
         LivingEntityRenderState state = renderPassInfo.renderState();
         snapshots.ifPresent(this.headBone, head -> {
            head.setRotX(-state.xRot * (float)(Math.PI / 180.0));
            head.setRotY(-state.yRot * (float)(Math.PI / 180.0));
         });
      }
   }

   @Override
   protected float getDeathMaxRotation(GeoRenderState renderState) {
      return this.deathRotation;
   }
}
