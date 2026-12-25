package net.mcreator.sharks.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class FishBrothItem extends Item {
   public FishBrothItem(Properties properties) {
      super(properties.stacksTo(1).craftRemainder(Items.BUCKET).rarity(Rarity.COMMON).food(new Builder().nutrition(7).saturationModifier(1.0F).build(), Consumables.DEFAULT_DRINK).usingConvertsTo(Items.BUCKET));
   }
}
