package com.dwurdy.sharks.item;

import com.dwurdy.sharks.entity.SeekingArrowEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** A bow whose arrows find their target. It takes ordinary arrows. */
public class MaelstromBowItem extends Item {
   private static final int USE_DURATION_TICKS = 99_999;
   private static final float MIN_POWER = 0.1F;

   public MaelstromBowItem() {
      super(new Properties().durability(500).rarity(Rarity.RARE));
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   @Override
   public int getEnchantmentValue() {
      return 10;
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity user) {
      return USE_DURATION_TICKS;
   }

   private static boolean hasArrow(Player player) {
      return player.getAbilities().instabuild || player.getInventory().contains(new ItemStack(Items.ARROW));
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      if (level instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(ParticleTypes.GLOW_SQUID_INK, player.getX(), player.getY() + 1.5, player.getZ(), 1, 0.0, 0.0, 0.0, 0.075);
         level.playSound(null, player.blockPosition(), SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.NEUTRAL, 2.0F, 1.0F);
      }
      if (!hasArrow(player)) {
         return InteractionResultHolder.fail(player.getItemInHand(hand));
      }
      player.startUsingItem(hand);
      return InteractionResultHolder.success(player.getItemInHand(hand));
   }

   @Override
   public void releaseUsing(ItemStack bow, Level level, LivingEntity user, int ticksLeft) {
      if (!(user instanceof ServerPlayer player)) {
         return;
      }
      float power = BowItem.getPowerForTime(this.getUseDuration(bow, player) - ticksLeft);
      if (power < MIN_POWER || !hasArrow(player)) {
         return;
      }
      SeekingArrowEntity.shoot(player, power, bow);
      boolean usesArrow = EnchantmentHelper.processAmmoUse(player.serverLevel(), bow, new ItemStack(Items.ARROW), 1) > 0;
      bow.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
      if (!player.getAbilities().instabuild) {
         if (usesArrow) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(Items.ARROW), 1, player.inventoryMenu.getCraftSlots());
         }
         player.serverLevel().sendParticles(ParticleTypes.GLOW_SQUID_INK, player.getX(), player.getY(), player.getZ(), 3, 0.25, 0.25, 0.25, 0.25);
         player.serverLevel().sendParticles(ParticleTypes.GLOW_SQUID_INK, player.getX(), player.getY(), player.getZ(), 3, 1.0, 1.0, 1.0, 0.5);
      }
   }
}
