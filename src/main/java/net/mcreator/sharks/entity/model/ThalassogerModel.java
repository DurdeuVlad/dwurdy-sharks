package net.mcreator.sharks.entity.model;

import net.mcreator.sharks.entity.ThalassogerEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ThalassogerModel extends GeoModel<ThalassogerEntity> {
   public ResourceLocation getAnimationResource(ThalassogerEntity entity) {
      return new ResourceLocation("dwurdysharks:animations/thalassoger.animation.json");
   }

   public ResourceLocation getModelResource(ThalassogerEntity entity) {
      return new ResourceLocation("dwurdysharks:geo/thalassoger.geo.json");
   }

   public ResourceLocation getTextureResource(ThalassogerEntity entity) {
      return new ResourceLocation("dwurdysharks:textures/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(ThalassogerEntity animatable, long instanceId, AnimationState animationState) {
      CoreGeoBone head = this.getAnimationProcessor().getBone("head");
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * (float) (Math.PI / 180.0));
         head.setRotY(entityData.netHeadYaw() * (float) (Math.PI / 180.0));
      }
   }
}
