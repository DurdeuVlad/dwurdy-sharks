package net.mcreator.sharks.entity.model;

import net.mcreator.sharks.entity.GreaterAxodileEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class GreaterAxodileModel extends GeoModel<GreaterAxodileEntity> {
   public ResourceLocation getAnimationResource(GreaterAxodileEntity entity) {
      return new ResourceLocation("dwurdysharks:animations/greateraxodile.animation.json");
   }

   public ResourceLocation getModelResource(GreaterAxodileEntity entity) {
      return new ResourceLocation("dwurdysharks:geo/greateraxodile.geo.json");
   }

   public ResourceLocation getTextureResource(GreaterAxodileEntity entity) {
      return new ResourceLocation("dwurdysharks:textures/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(GreaterAxodileEntity animatable, long instanceId, AnimationState animationState) {
      CoreGeoBone head = this.getAnimationProcessor().getBone("Head");
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * (float) (Math.PI / 180.0));
         head.setRotY(entityData.netHeadYaw() * (float) (Math.PI / 180.0));
      }
   }
}
