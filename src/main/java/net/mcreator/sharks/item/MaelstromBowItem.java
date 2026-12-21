package net.mcreator.sharks.item;

import net.mcreator.sharks.entity.SeekingArrowEntity;
import net.mcreator.sharks.procedures.MaelstromBowCanUseRangedItemProcedure;
import net.mcreator.sharks.procedures.MaelstromBowEntitySwingsItemProcedure;
import net.mcreator.sharks.procedures.MaelstromBowRangedItemShootsProjectileProcedure;
import net.mcreator.sharks.procedures.MaelstromBowRightclickedProcedure;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class MaelstromBowItem extends Item {
   public MaelstromBowItem() {
      super(new Properties().durability(500).rarity(Rarity.RARE));
   }

   public UseAnim getUseAnimation(ItemStack itemstack) {
      return UseAnim.BOW;
   }

   public int getEnchantmentValue() {
      return 10;
   }

   public int getUseDuration(ItemStack itemstack, LivingEntity livingEntity) {
      return 99999;
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
      InteractionResultHolder<ItemStack> ar = InteractionResultHolder.fail(entity.getItemInHand(hand));
      if (MaelstromBowCanUseRangedItemProcedure.execute(entity)) {
         ar = InteractionResultHolder.success(entity.getItemInHand(hand));
         entity.startUsingItem(hand);
      }

      MaelstromBowRightclickedProcedure.execute(world, entity);
      return ar;
   }

   public boolean onEntitySwing(ItemStack itemstack, LivingEntity entity) {
      boolean retval = super.onEntitySwing(itemstack, entity);
      MaelstromBowEntitySwingsItemProcedure.execute();
      return retval;
   }

   public void releaseUsing(ItemStack itemstack, Level world, LivingEntity entity, int time) {
      if (!world.isClientSide() && entity instanceof ServerPlayer player) {
         float pullingPower = BowItem.getPowerForTime(this.getUseDuration(itemstack, player) - time);
         if (pullingPower < 0.1) {
            return;
         }

         if (player.getAbilities().instabuild || MaelstromBowCanUseRangedItemProcedure.execute(player)) {
            SeekingArrowEntity projectile = SeekingArrowEntity.shoot(world, entity, world.getRandom(), pullingPower);
            projectile.pickup = Pickup.DISALLOWED;
            itemstack.hurtAndBreak(1, entity, LivingEntity.getSlotForHand(entity.getUsedItemHand()));
            MaelstromBowRangedItemShootsProjectileProcedure.execute(world, entity);
         }
      }
   }
}
