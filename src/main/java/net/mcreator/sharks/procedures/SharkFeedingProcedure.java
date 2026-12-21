package net.mcreator.sharks.procedures;

import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared "feed the shark, get a reward" interaction. Runs on the server only. */
public final class SharkFeedingProcedure {
   public static final int COOLDOWN_TICKS = 6000;
   private static final String FED_UNTIL_TAG = "dwurdysharks_fed_until";
   /** Flag used up to 1.4.1. It got stuck when the server stopped during the cooldown, so it is dropped on sight. */
   private static final String LEGACY_FLAG = "canBeMilked";

   private SharkFeedingProcedure() {
   }

   /**
    * Feeds {@code shark} if {@code feeder} holds {@code food} in either hand.
    *
    * @param sounds sounds played at the shark
    * @param reward receives the shark and the player once the food was accepted
    * @return true when the food was accepted
    */
   public static boolean feed(Entity shark, Entity feeder, Item food, int cooldownTicks, @Nullable String advancement,
      BiConsumer<LivingEntity, Player> reward, String... sounds) {
      if (!(shark instanceof LivingEntity living) || !(feeder instanceof Player player) || !(shark.level() instanceof ServerLevel level)) {
         return false;
      }
      InteractionHand hand = handHolding(player, food);
      if (hand == null || !living.isAlive()) {
         return false;
      }
      shark.getPersistentData().remove(LEGACY_FLAG);
      if (!EntityCooldown.tryStart(shark, FED_UNTIL_TAG, cooldownTicks)) {
         player.displayClientMessage(Component.translatable("message.dwurdysharks.feeding_cooldown"), true);
         return false;
      }
      living.swing(InteractionHand.MAIN_HAND, true);
      player.swing(hand, true);
      if (!player.getAbilities().instabuild) {
         ItemStack held = player.getItemInHand(hand);
         boolean bucket = held.is(net.mcreator.sharks.init.DwurdySharksModItems.FISH_BUCKET.get())
            || held.is(net.mcreator.sharks.init.DwurdySharksModItems.KRILL_BUCKET.get());
         held.shrink(1);
         if (bucket) {
            if (held.isEmpty()) {
               player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            } else {
               player.getInventory().placeItemBackInInventory(new ItemStack(Items.BUCKET));
            }
         }
      }
      for (String sound : sounds) {
         level.playSound(null, shark.blockPosition(), (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse(sound)),
            SoundSource.NEUTRAL, 1.0F, 1.0F);
      }
      reward.accept(living, player);
      level.sendParticles(ParticleTypes.CRIT, shark.getX(), shark.getY(), shark.getZ(), 5, 1.0, 1.0, 1.0, 1.0);
      if (advancement != null && player instanceof ServerPlayer serverPlayer) {
         award(serverPlayer, advancement);
      }
      return true;
   }

   public static void drop(Entity shark, ItemStack stack) {
      ItemEntity item = new ItemEntity(shark.level(), shark.getX(), shark.getY(), shark.getZ(), stack);
      item.setPickUpDelay(10);
      shark.level().addFreshEntity(item);
   }

   public static void award(ServerPlayer player, String id) {
      AdvancementHolder advancement = player.server.getAdvancements().get(ResourceLocation.parse(id));
      if (advancement == null) {
         return;
      }
      AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
      if (!progress.isDone()) {
         for (String criterion : progress.getRemainingCriteria()) {
            player.getAdvancements().award(advancement, criterion);
         }
      }
   }

   @Nullable
   static InteractionHand handHolding(Player player, Item item) {
      if (player.getMainHandItem().is(item)) {
         return InteractionHand.MAIN_HAND;
      }
      return player.getOffhandItem().is(item) ? InteractionHand.OFF_HAND : null;
   }
}
