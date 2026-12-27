package com.dwurdy.sharks.item;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Food from a bowl or a bucket that may do something extra. */
public class MealItem extends Item {
   @Nullable
   private final Supplier<MobEffectInstance> effect;

   public MealItem(Properties properties, @Nullable Supplier<MobEffectInstance> effect) {
      super(properties);
      this.effect = effect;
   }

   @Override
   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
      ItemStack left = super.finishUsingItem(stack, level, eater);
      if (this.effect != null && !level.isClientSide()) {
         eater.addEffect(this.effect.get());
      }
      return left;
   }
}
