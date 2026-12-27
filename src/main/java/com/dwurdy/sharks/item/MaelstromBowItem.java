package com.dwurdy.sharks.item;

import com.dwurdy.sharks.entity.SeekingArrowEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** A bow whose arrows find their target. It takes ordinary arrows. */
public class MaelstromBowItem extends Item {
   private static final int USE_DURATION_TICKS = 99_999;
   private static final int ENCHANTABILITY = 10;
   private static final float MIN_POWER = 0.1F;

   public MaelstromBowItem(Properties properties) {
      super(properties.durability(500).enchantable(ENCHANTABILITY).rarity(Rarity.RARE));
   }

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack stack) {
      return ItemUseAnimation.BOW;
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity user) {
      return USE_DURATION_TICKS;
   }

   private static boolean hasArrow(Player player) {
      return player.getAbilities().instabuild || player.getInventory().contains(new ItemStack(Items.ARROW));
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      if (level instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(ParticleTypes.GLOW_SQUID_INK, player.getX(), player.getY() + 1.5, player.getZ(), 1, 0.0, 0.0, 0.0, 0.075);
         level.playSound(null, player.blockPosition(), SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.NEUTRAL, 2.0F, 1.0F);
      }
      if (!hasArrow(player)) {
         return InteractionResult.FAIL;
      }
      player.startUsingItem(hand);
      return InteractionResult.SUCCESS;
   }

   @Override
   public boolean releaseUsing(ItemStack bow, Level level, LivingEntity user, int ticksLeft) {
      if (!(user instanceof ServerPlayer player)) {
         return false;
      }
      float power = BowItem.getPowerForTime(this.getUseDuration(bow, player) - ticksLeft);
      if (power < MIN_POWER || !hasArrow(player)) {
         return false;
      }
      SeekingArrowEntity.shoot(player, power, bow);
      boolean usesArrow = EnchantmentHelper.processAmmoUse(player.level(), bow, new ItemStack(Items.ARROW), 1) > 0;
      bow.hurtAndBreak(1, player, player.getUsedItemHand());
      if (!player.getAbilities().instabuild) {
         if (usesArrow) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(Items.ARROW), 1, player.inventoryMenu.getCraftSlots());
         }
         player.level().sendParticles(ParticleTypes.GLOW_SQUID_INK, player.getX(), player.getY(), player.getZ(), 3, 0.25, 0.25, 0.25, 0.25);
         player.level().sendParticles(ParticleTypes.GLOW_SQUID_INK, player.getX(), player.getY(), player.getZ(), 3, 1.0, 1.0, 1.0, 0.5);
      }
      return true;
   }
}
