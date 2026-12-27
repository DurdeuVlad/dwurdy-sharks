package com.dwurdy.sharks.client.renderer;

import com.dwurdy.sharks.client.model.FixedModel;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/** Draws items that have a model of their own, with see-through parts. */
public class TranslucentItemRenderer<T extends Item & GeoAnimatable> extends GeoItemRenderer<T> {
   private TranslucentItemRenderer(String model, String texture) {
      super(new FixedModel<>(model, texture));
   }

   /**
    * Forge asks an item for this while the item is still being constructed: before Minecraft can make a renderer, and
    * before the fields of the item have their values. So the names are only read when the item is drawn for the first time.
    */
   public static IClientItemExtensions provider(Supplier<String> model, Supplier<String> texture) {
      return new IClientItemExtensions() {
         @Nullable
         private TranslucentItemRenderer<?> renderer;

         @Override
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = new TranslucentItemRenderer<>(model.get(), texture.get());
            }
            return this.renderer;
         }
      };
   }

   @Override
   public RenderType getRenderType(T item, ResourceLocation texture, @Nullable MultiBufferSource buffers, float partialTick) {
      return RenderType.entityTranslucent(texture);
   }
}
