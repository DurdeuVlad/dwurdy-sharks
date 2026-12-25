package net.mcreator.sharks.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class MegalodonToothItem extends Item {
   public MegalodonToothItem(Properties properties) {
      super(properties.stacksTo(64).rarity(Rarity.RARE));
   }
}
