package net.mcreator.sharks.block.model;

import net.mcreator.sharks.block.entity.SharkPlushieTileEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SharkPlushieBlockModel extends GeoModel<SharkPlushieTileEntity> {
   public ResourceLocation getAnimationResource(SharkPlushieTileEntity animatable) {
      return new ResourceLocation("dwurdysharks:animations/blahaj.animation.json");
   }

   public ResourceLocation getModelResource(SharkPlushieTileEntity animatable) {
      return new ResourceLocation("dwurdysharks:geo/blahaj.geo.json");
   }

   public ResourceLocation getTextureResource(SharkPlushieTileEntity animatable) {
      return new ResourceLocation("dwurdysharks:textures/block/blahaj.png");
   }
}
