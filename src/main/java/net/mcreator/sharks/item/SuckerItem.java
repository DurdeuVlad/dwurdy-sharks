package net.mcreator.sharks.item;

import net.mcreator.sharks.effect.Wounds;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Dropped by remoras. Closes the wound of whoever uses it, or of the creature it is used on. */
public class SuckerItem extends Item {
   public SuckerItem(Properties properties) {
      super(properties);
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      Wounds.closeWithSucker(player, player);
      return super.use(level, player, hand);
   }
}
