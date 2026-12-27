package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemUseAnimation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

/** Whatever the bearer eats or drinks is gone in one gulp. */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public class MegaMouthEffect extends MobEffect {
   public MegaMouthEffect() {
      super(MobEffectCategory.BENEFICIAL, 0xFF82645A);
   }

   @SubscribeEvent
   public static void onUseItem(LivingEntityUseItemEvent.Start event) {
      ItemUseAnimation animation = event.getItem().getUseAnimation();
      if ((animation == ItemUseAnimation.EAT || animation == ItemUseAnimation.DRINK) && event.getEntity().hasEffect(DwurdySharksModMobEffects.MEGA_MOUTH)) {
         event.setDuration(1);
      }
   }
}
