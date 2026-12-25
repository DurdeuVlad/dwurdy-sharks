package net.mcreator.sharks.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class DentItem extends Item {
   public DentItem(Properties properties) {
      super(properties.stacksTo(64).rarity(Rarity.COMMON));
   }
}
