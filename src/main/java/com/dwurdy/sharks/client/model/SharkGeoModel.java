package com.dwurdy.sharks.client.model;

import com.dwurdy.sharks.DwurdySharksMod;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.resources.Identifier;

/**
 * GeckoLib model whose geometry and animation files share one name. The texture is asked from the
 * animatable each frame, because many sharks swap skins (variants, moods, tamed looks).
 */
public class SharkGeoModel<T extends GeoAnimatable> extends GeoModel<T> {
   private static final DataTicket<Identifier> TEXTURE = DataTicket.create("dwurdysharks_texture", Identifier.class);
   private final Identifier asset;
   private final Function<T, Identifier> texture;

   public SharkGeoModel(String asset, Function<T, Identifier> texture) {
      this.asset = id(asset);
      this.texture = texture;
   }

   /** Model of a block or item that always looks the same. */
   public static <T extends GeoAnimatable> SharkGeoModel<T> fixed(String asset, String texture) {
      Identifier path = id("textures/" + texture + ".png");
      return new SharkGeoModel<>(asset, animatable -> path);
   }

   public static Identifier entityTexture(String name) {
      return id("textures/entities/" + name + ".png");
   }

   private static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, path);
   }

   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return this.asset;
   }

   @Override
   public Identifier getAnimationResource(T animatable) {
      return this.asset;
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      return renderState.getGeckolibData(TEXTURE);
   }

   @Override
   public void addAdditionalStateData(T animatable, @Nullable Object relatedObject, GeoRenderState renderState) {
      renderState.addGeckolibData(TEXTURE, this.textureOf(animatable));
   }

   protected Identifier textureOf(T animatable) {
      return this.texture.apply(animatable);
   }
}
