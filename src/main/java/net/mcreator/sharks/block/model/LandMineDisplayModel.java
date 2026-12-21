package net.mcreator.sharks.block.model;

import net.mcreator.sharks.block.display.LandMineDisplayItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class LandMineDisplayModel extends GeoModel<LandMineDisplayItem> {
   public ResourceLocation getAnimationResource(LandMineDisplayItem animatable) {
      return new ResourceLocation("dwurdysharks:animations/landmine.animation.json");
   }

   public ResourceLocation getModelResource(LandMineDisplayItem animatable) {
      return new ResourceLocation("dwurdysharks:geo/landmine.geo.json");
   }

   public ResourceLocation getTextureResource(LandMineDisplayItem entity) {
      return new ResourceLocation("dwurdysharks:textures/block/landminedefault.png");
   }
}
