package net.mcreator.sharks.init;

import net.mcreator.sharks.potion.BleedingMobEffect;
import net.mcreator.sharks.potion.DetachedMobEffect;
import net.mcreator.sharks.potion.DryoutEffectMobEffect;
import net.mcreator.sharks.potion.FertilizedMobEffect;
import net.mcreator.sharks.potion.FrenzyMobEffect;
import net.mcreator.sharks.potion.JawsMobEffect;
import net.mcreator.sharks.potion.ParasiteMobEffect;
import net.mcreator.sharks.potion.PreyMobEffect;
import net.mcreator.sharks.potion.SealingPotionMobEffect;
import net.mcreator.sharks.procedures.FertilizedEffectExpiresProcedure;
import net.mcreator.sharks.procedures.FrenzyEffectExpiresProcedure;
import net.mcreator.sharks.procedures.JawsEffectExpiresProcedure;
import net.mcreator.sharks.procedures.ParasiteEffectExpiresProcedure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.MobEffectEvent.Expired;
import net.minecraftforge.event.entity.living.MobEffectEvent.Remove;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

@EventBusSubscriber
public class DwurdySharksModMobEffects {
   public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(Registries.MOB_EFFECT, "dwurdysharks");
   public static final RegistryObject<MobEffect> BLEEDING = REGISTRY.register("bleeding", () -> new BleedingMobEffect());
   public static final RegistryObject<MobEffect> JAWS = REGISTRY.register("jaws", () -> new JawsMobEffect());
   public static final RegistryObject<MobEffect> DRYOUT_EFFECT = REGISTRY.register("dryout_effect", () -> new DryoutEffectMobEffect());
   public static final RegistryObject<MobEffect> SEALING = REGISTRY.register("sealing", () -> new SealingPotionMobEffect());
   public static final RegistryObject<MobEffect> PARASITE = REGISTRY.register("parasite", () -> new ParasiteMobEffect());
   public static final RegistryObject<MobEffect> DETACHED = REGISTRY.register("detached", () -> new DetachedMobEffect());
   public static final RegistryObject<MobEffect> PREY = REGISTRY.register("prey", () -> new PreyMobEffect());
   public static final RegistryObject<MobEffect> FRENZY = REGISTRY.register("frenzy", () -> new FrenzyMobEffect());
   public static final RegistryObject<MobEffect> FERTILIZED = REGISTRY.register("fertilized", () -> new FertilizedMobEffect());

   @SubscribeEvent
   public static void onEffectRemoved(Remove event) {
      MobEffectInstance effectInstance = event.getEffectInstance();
      if (effectInstance != null) {
         expireEffects(event.getEntity(), effectInstance);
      }
   }

   @SubscribeEvent
   public static void onEffectExpired(Expired event) {
      MobEffectInstance effectInstance = event.getEffectInstance();
      if (effectInstance != null) {
         expireEffects(event.getEntity(), effectInstance);
      }
   }

   private static void expireEffects(Entity entity, MobEffectInstance effectInstance) {
      if (effectInstance.getEffect() == JAWS.get()) {
         JawsEffectExpiresProcedure.execute();
      } else if (effectInstance.getEffect() == PARASITE.get()) {
         ParasiteEffectExpiresProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
      } else if (effectInstance.getEffect() == FRENZY.get()) {
         FrenzyEffectExpiresProcedure.execute(entity.level(), entity);
      } else if (effectInstance.getEffect() == FERTILIZED.get()) {
         FertilizedEffectExpiresProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ());
      }
   }
}
