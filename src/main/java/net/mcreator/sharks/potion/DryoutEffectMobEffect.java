package net.mcreator.sharks.potion;

import net.minecraft.server.level.ServerLevel;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.mcreator.sharks.procedures.DryoutEffectOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber
public class DryoutEffectMobEffect extends MobEffect {
   public DryoutEffectMobEffect() {
      super(MobEffectCategory.HARMFUL, -6646126);
   }

   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return true;
   }

   public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
      DryoutEffectOnEffectActiveTickProcedure.execute(entity.level(), entity);
      return super.applyEffectTick(level, entity, amplifier);
   }

   @SubscribeEvent
   public static void registerMobEffectExtensions(RegisterClientExtensionsEvent event) {
      event.registerMobEffect(
         new IClientMobEffectExtensions() {
            public boolean isVisibleInInventory(MobEffectInstance effect) {
               return false;
            }

            public boolean isVisibleInGui(MobEffectInstance effect) {
               return false;
            }
         },
         new MobEffect[]{(MobEffect)DwurdySharksModMobEffects.DRYOUT_EFFECT.get()}
      );
   }
}
