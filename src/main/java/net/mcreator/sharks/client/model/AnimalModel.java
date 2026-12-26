package net.mcreator.sharks.client.model;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.mcreator.sharks.entity.OceanAnimal;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/** Shape, animations and texture of one animal. The texture is the animal's own: some species change it while they live. */
public class AnimalModel<T extends OceanAnimal> extends GeoModel<T> {
   private final ResourceLocation model;
   private final ResourceLocation animations;
   private final Map<String, ResourceLocation> textures = new HashMap<>();
   @Nullable
   private String head;

   /** @param name file name of the shape and its animations */
   public AnimalModel(String name) {
      this.model = file("geo/" + name + ".geo.json");
      this.animations = file("animations/" + name + ".animation.json");
   }

   /** Lets one part of the shape follow where the animal looks. */
   public void turnHead(String part) {
      this.head = part;
   }

   private static ResourceLocation file(String path) {
      return ResourceLocation.fromNamespaceAndPath("dwurdysharks", path);
   }

   @Override
   public ResourceLocation getModelResource(T animal) {
      return this.model;
   }

   @Override
   public ResourceLocation getAnimationResource(T animal) {
      return this.animations;
   }

   @Override
   public ResourceLocation getTextureResource(T animal) {
      return this.textures.computeIfAbsent(animal.getTexture(), name -> file("textures/entities/" + name + ".png"));
   }

   @Override
   public void setCustomAnimations(T animal, long instanceId, AnimationState<T> state) {
      if (this.head == null) {
         return;
      }
      GeoBone bone = this.getAnimationProcessor().getBone(this.head);
      if (bone != null) {
         EntityModelData look = state.getData(DataTickets.ENTITY_MODEL_DATA);
         bone.setRotX(look.headPitch() * Mth.DEG_TO_RAD);
         bone.setRotY(look.netHeadYaw() * Mth.DEG_TO_RAD);
      }
   }
}
