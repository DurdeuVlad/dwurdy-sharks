package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.entity.CookiecutterSharkEntity;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/** Cookiecutter sharks that hang on to a victim: how they get on, what they do there and how they come off. */
@EventBusSubscriber
public final class Parasites {
   private static final float DAMAGE = 0.125F;

   private Parasites() {
   }

   // ---- getting on ----

   /** A cookiecutter shark that bites becomes the parasite itself. */
   static void attachBiter(LivingEntity victim, LivingEntity attacker) {
      if (attacker instanceof CookiecutterSharkEntity && canCarry(victim)) {
         attach(victim);
         attacker.discard();
      }
   }

   /** A live cookiecutter shark in the hand of an attacker, main hand first, is set on the victim. */
   static void attachFromHand(LivingEntity victim, LivingEntity attacker) {
      if (!canCarry(victim) || victim.hasEffect(DwurdySharksModMobEffects.SEALING.get())) {
         return;
      }
      for (InteractionHand hand : InteractionHand.values()) {
         if (attacker.getItemInHand(hand).is(DwurdySharksModItems.COOKIECUTTER_SHARK_LIVE.get())) {
            play(victim, SoundEvents.BEEHIVE_ENTER);
            attacker.setItemInHand(hand, ItemStack.EMPTY);
            attach(victim);
            return;
         }
      }
   }

   private static boolean canCarry(LivingEntity victim) {
      return DwurdySharksConfig.PARASITE_ENABLED.get() && !(victim instanceof CookiecutterSharkEntity) && !victim.hasEffect(DwurdySharksModMobEffects.PARASITE.get());
   }

   private static void attach(LivingEntity victim) {
      addQuietly(victim, DwurdySharksModMobEffects.PARASITE.get(), DwurdySharksConfig.ticks(DwurdySharksConfig.PARASITE_ATTACHED_SECONDS), 0);
   }

   // ---- staying ----

   static void suck(LivingEntity victim) {
      if (victim.level() instanceof ServerLevel level
         && !(victim instanceof CookiecutterSharkEntity)
         && !(victim instanceof Player player && player.getAbilities().instabuild)
         && !victim.hasEffect(DwurdySharksModMobEffects.SEALING.get())) {
         victim.hurt(Wounds.damage(level), DAMAGE);
      }
   }

   // ---- coming off ----

   /** An empty hand, main hand first, picks the parasite off. */
   @SubscribeEvent
   public static void onRightClickEntity(PlayerInteractEvent.EntityInteract event) {
      Player player = event.getEntity();
      if (player.level().isClientSide() || event.getHand() != player.getUsedItemHand()
         || !(event.getTarget() instanceof LivingEntity victim) || !victim.hasEffect(DwurdySharksModMobEffects.PARASITE.get())) {
         return;
      }
      for (InteractionHand hand : InteractionHand.values()) {
         if (player.getItemInHand(hand).isEmpty()) {
            play(victim, SoundEvents.BEEHIVE_EXIT);
            player.swing(hand, true);
            // Detached: the shark goes into the hand, so none may drop off by itself.
            addQuietly(victim, DwurdySharksModMobEffects.DETACHED.get(), 1, 0);
            victim.removeEffect(DwurdySharksModMobEffects.PARASITE.get());
            player.setItemInHand(hand, new ItemStack(DwurdySharksModItems.COOKIECUTTER_SHARK_LIVE.get()));
            return;
         }
      }
   }

   /** A parasite that has had enough drops off, leaving a wound that is safe from the next one for a moment. */
   static void dropOff(LivingEntity victim) {
      if (!(victim.level() instanceof ServerLevel level) || victim instanceof CookiecutterSharkEntity || victim.hasEffect(DwurdySharksModMobEffects.DETACHED.get())) {
         return;
      }
      play(victim, SoundEvents.BEEHIVE_EXIT);
      Entity shark = DwurdySharksModEntities.COOKIECUTTER_SHARK.get().spawn(level, victim.blockPosition(), MobSpawnType.MOB_SUMMONED);
      if (shark != null) {
         shark.setYRot(level.getRandom().nextFloat() * 360.0F);
      }
      addQuietly(victim, DwurdySharksModMobEffects.BLEEDING.get(), 60, 0);
      addQuietly(victim, DwurdySharksModMobEffects.SEALING.get(), 20, 0);
      addQuietly(victim, DwurdySharksModMobEffects.DETACHED.get(), 60, 0);
   }

   /** The parasite leaves a dead victim. */
   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      LivingEntity victim = event.getEntity();
      if (!(victim.level() instanceof ServerLevel level) || !victim.hasEffect(DwurdySharksModMobEffects.PARASITE.get())) {
         return;
      }
      if (!victim.isAlive()) {
         addQuietly(victim, DwurdySharksModMobEffects.SEALING.get(), 60, 1);
         Entity shark = DwurdySharksModEntities.COOKIECUTTER_SHARK.get().spawn(level, victim.blockPosition(), MobSpawnType.MOB_SUMMONED);
         if (shark != null) {
            shark.setDeltaMovement(Vec3.ZERO);
         }
      }
      addQuietly(victim, DwurdySharksModMobEffects.DETACHED.get(), 60, 0);
   }

   static void play(LivingEntity victim, SoundEvent sound) {
      victim.level().playSound(null, victim.blockPosition(), sound, SoundSource.NEUTRAL, 1.0F, 1.0F);
   }

   private static void addQuietly(LivingEntity victim, MobEffect effect, int ticks, int amplifier) {
      victim.addEffect(new MobEffectInstance(effect, ticks, amplifier, true, false));
   }
}
