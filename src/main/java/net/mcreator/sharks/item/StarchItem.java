package net.mcreator.sharks.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class StarchItem extends Item {
   public StarchItem(Properties properties) {
      super(properties.stacksTo(64).rarity(Rarity.COMMON));
   }
}
