package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksItemTags;
import com.dwurdy.sharks.init.DwurdySharksModMobEffects;
import com.dwurdy.sharks.item.MutatedEggItem;
import com.dwurdy.sharks.item.SharkBucketItem;
import com.dwurdy.sharks.network.RiptideChargesPayload;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.ExperienceBottleItem;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * What a fed thresher shark gives: charges, each good for one dash through the water with any item that has no use of
 * its own.
 */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public final class RiptideCharges {
   private static final String TAG = "dwurdysharks_riptide_charges";
   private static final int SPIN_TICKS = 20;
   private static final double CLEAR_WAY = 5.0;

   private RiptideCharges() {
   }

   public static int get(Player player) {
      return player.getPersistentData().getInt(TAG);
   }

   public static void set(Player player, int charges) {
      player.getPersistentData().putInt(TAG, Math.max(0, charges));
      sync(player);
   }

   private static void sync(Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         RiptideChargesPayload.send(serverPlayer, get(player));
      }
   }

   /** For feeding a thresher shark. */
   public static void reward(Player player) {
      int gained = DwurdySharksConfig.THRESHER_CHARGES_PER_FEEDING.get();
      if (gained <= 0 || !(player.level() instanceof ServerLevel level)) {
         return;
      }
      set(player, (int)Math.min(DwurdySharksConfig.THRESHER_MAX_CHARGES.get(), (long)get(player) + gained));
      player.displayClientMessage(Component.translatable("message.dwurdysharks.riptide_charges", get(player)), true);
      level.playSound(null, player.blockPosition(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.0F);
      level.sendParticles(ParticleTypes.NAUTILUS, player.getX(), player.getY() + 1.0, player.getZ(), 20, 1.0, 1.0, 1.0, 0.1);
   }

   // ---- the dash ----

   @SubscribeEvent
   public static void onUseItem(PlayerInteractEvent.RightClickItem event) {
      if (event.getHand() == InteractionHand.MAIN_HAND && event.getEntity() instanceof ServerPlayer player) {
         dash(player, event.getItemStack());
      }
   }

   /** @return whether the player dashed */
   public static boolean dash(ServerPlayer player, ItemStack held) {
      if (get(player) <= 0 || !player.isInWaterRainOrBubble() && !player.hasEffect(DwurdySharksModMobEffects.FRENZY.get())
         || player.isPassenger() || player.isAutoSpinAttack() || hasUseOfItsOwn(held) || looksAtSomeone(player)) {
         return false;
      }
      if (!player.getAbilities().instabuild) {
         set(player, get(player) - 1);
      }
      player.setDeltaMovement(player.getLookAngle().scale(DwurdySharksConfig.THRESHER_DASH_SPEED.get()));
      player.hurtMarked = true;
      player.resetFallDistance();
      player.startAutoSpinAttack(SPIN_TICKS);
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.PLAYERS, 1.0F, 1.0F);
      return true;
   }

   /** Someone who eats, shoots, throws or empties a bucket wants to do just that. */
   private static boolean hasUseOfItsOwn(ItemStack held) {
      Item item = held.getItem();
      return held.getUseAnimation() != UseAnim.NONE || held.isEdible() || held.is(DwurdySharksItemTags.NO_THRESHER_DASH)
         || item instanceof ProjectileWeaponItem || item instanceof SnowballItem || item instanceof EggItem || item instanceof ExperienceBottleItem || item instanceof FireworkRocketItem || item instanceof FishingRodItem || item instanceof PotionItem
         || item instanceof BucketItem || item instanceof SharkBucketItem || item instanceof SpawnEggItem || item instanceof MutatedEggItem;
   }

   private static boolean looksAtSomeone(Player player) {
      Vec3 eyes = player.getEyePosition();
      Vec3 reach = player.getLookAngle().scale(CLEAR_WAY);
      return ProjectileUtil.getEntityHitResult(player, eyes, eyes.add(reach), player.getBoundingBox().expandTowards(reach).inflate(1.0),
         other -> !other.isSpectator() && other.isAlive() && other.isPickable(), CLEAR_WAY * CLEAR_WAY) != null;
   }

   // ---- keeping the count ----

   /** A new body gets the old count, except after death. */
   @SubscribeEvent
   public static void onClone(PlayerEvent.Clone event) {
      if (!event.isWasDeath() || DwurdySharksConfig.THRESHER_KEEP_CHARGES_ON_DEATH.get()) {
         event.getEntity().getPersistentData().putInt(TAG, get(event.getOriginal()));
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      sync(event.getEntity());
   }

   @SubscribeEvent
   public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
      sync(event.getEntity());
   }

   @SubscribeEvent
   public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
      sync(event.getEntity());
   }
}
