package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/** Whatever the bearer eats or drinks is gone in one gulp. */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public class MegaMouthEffect extends MobEffect {
   public MegaMouthEffect() {
      super(MobEffectCategory.BENEFICIAL, 0xFF82645A);
   }

   @SubscribeEvent
   public static void onUseItem(LivingEntityUseItemEvent.Start event) {
      UseAnim animation = event.getItem().getUseAnimation();
      if ((animation == UseAnim.EAT || animation == UseAnim.DRINK) && event.getEntity().hasEffect(DwurdySharksModMobEffects.MEGA_MOUTH.get())) {
         event.setDuration(1);
      }
   }
}
