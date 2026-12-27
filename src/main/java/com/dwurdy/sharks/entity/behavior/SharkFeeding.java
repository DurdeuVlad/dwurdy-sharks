package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Shared "feed the shark, get a reward" interaction. Runs on the server only. */
public final class SharkFeeding {
   private static final String FED_UNTIL_TAG = "dwurdysharks_fed_until";
   /** Flag used up to 1.4.1. It got stuck when the server stopped during the cooldown, so it is dropped on sight. */
   private static final String LEGACY_FLAG = "canBeMilked";

   private SharkFeeding() {
   }

   /** Feeds {@code shark} with the usual time between two meals. See the other overload. */
   public static boolean feed(LivingEntity shark, Player player, Item food, @Nullable String advancement, Runnable reward, SoundEvent... sounds) {
      return feed(shark, player, food, DwurdySharksConfig.FEEDING_COOLDOWN_SECONDS, advancement, reward, sounds);
   }

   /**
    * Feeds {@code shark} if {@code player} holds {@code food} in either hand.
    *
    * @param cooldownSeconds setting that holds the time until the shark can be fed again
    * @param advancement id of the advancement the player earns, or null
    * @param reward runs once the food was accepted
    * @param sounds sounds played at the shark
    * @return true when the food was accepted
    */
   public static boolean feed(LivingEntity shark, Player player, Item food, ModConfigSpec.IntValue cooldownSeconds, @Nullable String advancement,
      Runnable reward, SoundEvent... sounds) {
      if (!(shark.level() instanceof ServerLevel level) || !shark.isAlive() || !DwurdySharksConfig.FEEDING_ENABLED.get()) {
         return false;
      }
      InteractionHand hand = handHolding(player, food);
      if (hand == null) {
         return false;
      }

      boolean meal = food == DwurdySharksModItems.FISH_BUCKET.get() || food == DwurdySharksModItems.KRILL_BUCKET.get();
      if (meal && shark instanceof Mob mob && Stomach.isFull(mob)) {
         player.displayClientMessage(Component.translatable("message.dwurdysharks.shark_full"), true);
         return false;
      }
      shark.getPersistentData().remove(LEGACY_FLAG);
      if (!EntityCooldown.tryStart(shark, FED_UNTIL_TAG, DwurdySharksConfig.ticks(cooldownSeconds))) {
         player.displayClientMessage(Component.translatable("message.dwurdysharks.feeding_cooldown"), true);
         return false;
      }

      shark.swing(InteractionHand.MAIN_HAND, true);
      player.swing(hand, true);
      if (!player.getAbilities().instabuild) {
         takeFood(player, hand);
      }
      for (SoundEvent sound : sounds) {
         level.playSound(null, shark.blockPosition(), sound, SoundSource.NEUTRAL, 1.0F, 1.0F);
      }
      if (meal && shark instanceof Mob mob && Stomach.has(mob)) {
         Stomach.eat(mob, DwurdySharksConfig.STOMACH_BUCKET_FILLS.get());
      }
      reward.run();
      if (food != DwurdySharksModItems.EGG_CAPSULE.get()) {
         SharkLoot.dropFeedingReward(level, shark);
      }
      level.sendParticles(ParticleTypes.CRIT, shark.getX(), shark.getY(), shark.getZ(), 5, 1.0, 1.0, 1.0, 1.0);
      if (advancement != null) {
         Advancements.award(player, advancement);
      }
      return true;
   }

   /** Takes one piece of food out of the hand and gives the empty bucket back. */
   private static void takeFood(Player player, InteractionHand hand) {
      ItemStack held = player.getItemInHand(hand);
      boolean bucket = held.is(DwurdySharksModItems.FISH_BUCKET.get()) || held.is(DwurdySharksModItems.KRILL_BUCKET.get());
      held.shrink(1);
      if (!bucket) {
         return;
      }
      if (held.isEmpty()) {
         player.setItemInHand(hand, new ItemStack(Items.BUCKET));
      } else {
         player.getInventory().placeItemBackInInventory(new ItemStack(Items.BUCKET));
      }
   }

   /** Gives the player an effect for feeding, for {@code ticks} scaled by the configured percentage. */
   public static void bonus(Player player, Holder<MobEffect> effect, int ticks, int amplifier) {
      int scaled = (int)(ticks * (long)DwurdySharksConfig.FEEDING_BONUS_DURATION_PERCENT.get() / 100L);
      if (scaled > 0) {
         player.addEffect(new MobEffectInstance(effect, scaled, amplifier));
      }
   }

   @Nullable
   private static InteractionHand handHolding(Player player, Item item) {
      if (player.getMainHandItem().is(item)) {
         return InteractionHand.MAIN_HAND;
      }
      return player.getOffhandItem().is(item) ? InteractionHand.OFF_HAND : null;
   }
}
