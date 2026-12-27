package com.dwurdy.sharks.item;

import com.dwurdy.sharks.effect.Wounds;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksItemTags;
import com.dwurdy.sharks.init.DwurdySharksModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;

/** A club set with shark teeth. Every hit leaves a deep wound. */
public class SharkToothClubItem extends Item {
   private static final ToolMaterial MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 1250, 4.0F, 0.0F, 10, DwurdySharksItemTags.REPAIRS_SHARK_TOOTH_CLUB);

   public SharkToothClubItem(Properties properties) {
      super(properties.sword(MATERIAL, 6.0F, -2.4F));
   }

   @Override
   public void hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
      strike(victim);
   }

   public static void strike(LivingEntity victim) {
      if (!victim.level().isClientSide()) {
         victim.level().playSound(null, victim.blockPosition(), DwurdySharksModSounds.CLUB_HIT.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
         Wounds.wound(victim, DwurdySharksConfig.WEAPON_WOUND_SECONDS.get(), 1, false, true);
      }
   }
}
