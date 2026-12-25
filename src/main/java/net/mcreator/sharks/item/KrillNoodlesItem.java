package net.mcreator.sharks.item;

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

public class KrillNoodlesItem extends Item {
   public KrillNoodlesItem(Properties properties) {
      super(properties.stacksTo(1).rarity(Rarity.COMMON).food(new Builder().nutrition(8).saturationModifier(1.5F).build()).usingConvertsTo(Items.BOWL));
   }
}
