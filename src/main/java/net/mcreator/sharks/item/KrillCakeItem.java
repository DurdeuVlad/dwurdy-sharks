package net.mcreator.sharks.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class KrillCakeItem extends Item {
   public KrillCakeItem(Properties properties) {
      super(properties.stacksTo(64).rarity(Rarity.COMMON).food(new Builder().nutrition(5).saturationModifier(2.4F).build()));
   }
}
