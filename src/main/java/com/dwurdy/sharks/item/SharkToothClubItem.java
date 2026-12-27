package com.dwurdy.sharks.item;

import com.dwurdy.sharks.effect.Wounds;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import com.dwurdy.sharks.init.DwurdySharksModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.common.Tags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

/** A club set with shark teeth. Every hit leaves a deep wound. */
public class SharkToothClubItem extends SwordItem {
   private static final Tier TIER = new ForgeTier(0, 1250, 4.0F, 0.0F, 10, Tags.Blocks.NEEDS_WOOD_TOOL, () -> Ingredient.of(DwurdySharksModItems.SHARK_TOOTH.get()));

   public SharkToothClubItem() {
      super(TIER, 6, -2.4F, new Properties());
   }

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
      strike(victim);
      return super.hurtEnemy(stack, victim, attacker);
   }

   public static void strike(LivingEntity victim) {
      if (!victim.level().isClientSide()) {
         victim.level().playSound(null, victim.blockPosition(), DwurdySharksModSounds.CLUB_HIT.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
         Wounds.wound(victim, DwurdySharksConfig.WEAPON_WOUND_SECONDS.get(), 1, false, true);
      }
   }
}
