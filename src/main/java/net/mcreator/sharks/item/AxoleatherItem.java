package net.mcreator.sharks.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class AxoleatherItem extends Item {
   public AxoleatherItem(Properties properties) {
      super(properties.stacksTo(64).rarity(Rarity.COMMON));
   }
}
