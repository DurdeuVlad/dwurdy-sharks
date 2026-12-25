package net.mcreator.sharks.item;

import net.mcreator.sharks.init.DwurdySharksItemTags;
import net.mcreator.sharks.procedures.SharkToothClubLivingEntityIsHitWithToolProcedure;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;

public class SharkToothClubItem extends Item {
   private static final ToolMaterial MATERIAL = new ToolMaterial(
      BlockTags.INCORRECT_FOR_WOODEN_TOOL, 1250, 4.0F, 0.0F, 10, DwurdySharksItemTags.REPAIRS_SHARK_TOOTH_CLUB
   );

   public SharkToothClubItem(Properties properties) {
      super(properties.sword(MATERIAL, 6.0F, -2.4F));
   }

   @Override
   public void hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
      SharkToothClubLivingEntityIsHitWithToolProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
   }
}
