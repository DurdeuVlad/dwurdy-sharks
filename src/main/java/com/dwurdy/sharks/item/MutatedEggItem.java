package com.dwurdy.sharks.item;

import com.dwurdy.sharks.entity.MutatedEggProjectileEntity;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** Thrown, it hatches into a shark minion. Crafted, it becomes an egg capsule. */
public class MutatedEggItem extends Item {
   private static final float SPEED = 2.0F;

   public MutatedEggItem() {
      super(new Properties().stacksTo(1).rarity(Rarity.RARE));
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack egg = player.getItemInHand(hand);
      // The setting is only known to the server, so the client waits for its answer.
      if (level.isClientSide()) {
         return InteractionResultHolder.consume(egg);
      }
      if (!DwurdySharksConfig.MINION_HATCHING_ENABLED.get()) {
         return InteractionResultHolder.pass(egg);
      }
      MutatedEggProjectileEntity thrown = new MutatedEggProjectileEntity(level, player);
      thrown.setItem(egg);
      thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, SPEED, 0.0F);
      level.addFreshEntity(thrown);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.PLAYERS, 1.0F, 1.0F);
      player.awardStat(Stats.ITEM_USED.get(this));
      player.swing(hand, true);
      if (!player.getAbilities().instabuild) {
         egg.shrink(1);
      }
      return InteractionResultHolder.consume(egg);
   }
}
