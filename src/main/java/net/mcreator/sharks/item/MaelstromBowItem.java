package net.mcreator.sharks.item;

import net.mcreator.sharks.entity.SeekingArrowEntity;
import net.mcreator.sharks.procedures.MaelstromBowCanUseRangedItemProcedure;
import net.mcreator.sharks.procedures.MaelstromBowEntitySwingsItemProcedure;
import net.mcreator.sharks.procedures.MaelstromBowRangedItemShootsProjectileProcedure;
import net.mcreator.sharks.procedures.MaelstromBowRightclickedProcedure;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class MaelstromBowItem extends Item {
   public MaelstromBowItem(Properties properties) {
      super(properties.durability(500).enchantable(10).rarity(Rarity.RARE));
   }

   public ItemUseAnimation getUseAnimation(ItemStack itemstack) {
      return ItemUseAnimation.BOW;
   }

   public int getUseDuration(ItemStack itemstack, LivingEntity livingEntity) {
      return 99999;
   }

   public InteractionResult use(Level world, Player entity, InteractionHand hand) {
      InteractionResult result = InteractionResult.FAIL;
      if (MaelstromBowCanUseRangedItemProcedure.execute(entity)) {
         result = InteractionResult.SUCCESS;
         entity.startUsingItem(hand);
      }

      MaelstromBowRightclickedProcedure.execute(world, entity);
      return result;
   }

   public boolean onEntitySwing(ItemStack itemstack, LivingEntity entity, InteractionHand hand) {
      boolean retval = super.onEntitySwing(itemstack, entity, hand);
      MaelstromBowEntitySwingsItemProcedure.execute();
      return retval;
   }

   public boolean releaseUsing(ItemStack itemstack, Level world, LivingEntity entity, int time) {
      if (!world.isClientSide() && entity instanceof ServerPlayer player) {
         float pullingPower = BowItem.getPowerForTime(this.getUseDuration(itemstack, player) - time);
         if (pullingPower < 0.1) {
            return false;
         }

         if (player.getAbilities().instabuild || MaelstromBowCanUseRangedItemProcedure.execute(player)) {
            SeekingArrowEntity projectile = SeekingArrowEntity.shoot(world, entity, world.getRandom(), pullingPower);
            projectile.pickup = Pickup.DISALLOWED;
            itemstack.hurtAndBreak(1, entity, entity.getUsedItemHand());
            MaelstromBowRangedItemShootsProjectileProcedure.execute(world, entity);
            return true;
         }
      }

      return false;
   }
}
