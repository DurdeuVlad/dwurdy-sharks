package com.dwurdy.sharks.client.model;

import com.dwurdy.sharks.entity.OceanAnimal;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/** Shape, animations and texture of one animal. The texture is the animal's own: some species change it while they live. */
public class AnimalModel<T extends OceanAnimal> extends GeoModel<T> {
   private final ResourceLocation model;
   private final ResourceLocation animations;
   private final Map<String, ResourceLocation> textures = new HashMap<>();
   @Nullable
   private String head;
   @Nullable
   private String youngTexture;
   @Nullable
   private String famousName;
   @Nullable
   private String famousTexture;

   /** @param name file name of the shape and its animations */
   public AnimalModel(String name) {
      this.model = file("geo/" + name + ".geo.json");
      this.animations = file("animations/" + name + ".animation.json");
   }

   /** Lets one part of the shape follow where the animal looks. */
   public void turnHead(String part) {
      this.head = part;
   }

   /** Gives the young a texture of their own. */
   public void drawYoungWith(String texture) {
      this.youngTexture = texture;
   }

   /** Gives the one animal with this name a texture of its own. */
   public void drawNamedWith(String name, String texture) {
      this.famousName = name;
      this.famousTexture = texture;
   }

   private static ResourceLocation file(String path) {
      return new ResourceLocation("dwurdysharks", path);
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
      return this.textures.computeIfAbsent(this.textureName(animal), name -> file("textures/entities/" + name + ".png"));
   }

   private String textureName(T animal) {
      if (this.famousName != null && animal instanceof LivingEntity living && living.hasCustomName()
         && living.getCustomName().getString().equals(this.famousName)) {
         return this.famousTexture;
      }
      return this.youngTexture != null && animal instanceof AgeableMob ageable && ageable.isBaby() ? this.youngTexture : animal.getTexture();
   }

   @Override
   public void setCustomAnimations(T animal, long instanceId, AnimationState<T> state) {
      if (this.head == null) {
         return;
      }
      CoreGeoBone bone = this.getAnimationProcessor().getBone(this.head);
      if (bone != null) {
         EntityModelData look = state.getData(DataTickets.ENTITY_MODEL_DATA);
         bone.setRotX(look.headPitch() * Mth.DEG_TO_RAD);
         bone.setRotY(look.netHeadYaw() * Mth.DEG_TO_RAD);
      }
   }
}
