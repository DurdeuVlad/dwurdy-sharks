package com.dwurdy.sharks.client.model;

import com.dwurdy.sharks.entity.OceanAnimal;
import javax.annotation.Nullable;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;

/** Shape, animations and texture of one animal. The texture is the animal's own: some species change it while they live. */
public class AnimalModel<T extends OceanAnimal> extends SharkGeoModel<T> {
   @Nullable
   private String youngTexture;
   @Nullable
   private String famousName;
   @Nullable
   private String famousTexture;

   /** @param name file name of the shape and its animations */
   public AnimalModel(String name) {
      super(name, animal -> entityTexture(animal.getTexture()));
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

   @Override
   protected Identifier textureOf(T animal) {
      if (this.famousName != null && animal instanceof LivingEntity living && living.hasCustomName()
         && living.getCustomName().getString().equals(this.famousName)) {
         return entityTexture(this.famousTexture);
      }
      return this.youngTexture != null && animal instanceof AgeableMob ageable && ageable.isBaby() ? entityTexture(this.youngTexture) : super.textureOf(animal);
   }
}
