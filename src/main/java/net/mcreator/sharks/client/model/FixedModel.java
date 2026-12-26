package net.mcreator.sharks.client.model;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

/** A model that always looks the same: one shape, one texture, one set of animations. */
public class FixedModel<T extends GeoAnimatable> extends GeoModel<T> {
   private final ResourceLocation model;
   private final ResourceLocation texture;
   private final ResourceLocation animations;

   /** @param model file name of the shape and its animations, {@code texture} a path below {@code textures} */
   public FixedModel(String model, String texture) {
      this.model = file("geo/" + model + ".geo.json");
      this.texture = file("textures/" + texture + ".png");
      this.animations = file("animations/" + model + ".animation.json");
   }

   private static ResourceLocation file(String path) {
      return ResourceLocation.fromNamespaceAndPath("dwurdysharks", path);
   }

   @Override
   public ResourceLocation getModelResource(T animatable) {
      return this.model;
   }

   @Override
   public ResourceLocation getTextureResource(T animatable) {
      return this.texture;
   }

   @Override
   public ResourceLocation getAnimationResource(T animatable) {
      return this.animations;
   }
}
