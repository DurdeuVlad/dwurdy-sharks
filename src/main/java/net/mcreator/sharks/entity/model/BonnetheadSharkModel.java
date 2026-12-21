package net.mcreator.sharks.entity.model;

import net.mcreator.sharks.entity.BonnetheadSharkEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BonnetheadSharkModel extends GeoModel<BonnetheadSharkEntity> {
   public ResourceLocation getAnimationResource(BonnetheadSharkEntity entity) {
      return new ResourceLocation("dwurdysharks:animations/bonnethead_shark.animation.json");
   }

   public ResourceLocation getModelResource(BonnetheadSharkEntity entity) {
      return new ResourceLocation("dwurdysharks:geo/bonnethead_shark.geo.json");
   }

   public ResourceLocation getTextureResource(BonnetheadSharkEntity entity) {
      return new ResourceLocation("dwurdysharks:textures/entities/" + entity.getTexture() + ".png");
   }
}
