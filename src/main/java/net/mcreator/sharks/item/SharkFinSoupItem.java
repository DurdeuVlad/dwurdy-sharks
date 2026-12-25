package net.mcreator.sharks.item;

import net.mcreator.sharks.procedures.SharkFinSoupPlayerFinishesUsingItemProcedure;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class SharkFinSoupItem extends Item {
   public SharkFinSoupItem(Properties properties) {
      super(properties.stacksTo(1).rarity(Rarity.RARE).food(new Builder().nutrition(10).saturationModifier(2.5F).build()).usingConvertsTo(Items.BOWL));
   }

   public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
      ItemStack remaining = super.finishUsingItem(itemstack, world, entity);
      SharkFinSoupPlayerFinishesUsingItemProcedure.execute(entity);
      return remaining;
   }
}
