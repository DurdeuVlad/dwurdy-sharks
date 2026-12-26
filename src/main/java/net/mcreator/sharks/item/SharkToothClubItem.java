package net.mcreator.sharks.item;

import net.mcreator.sharks.effect.Wounds;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

/** A club set with shark teeth. Every hit leaves a deep wound. */
public class SharkToothClubItem extends SwordItem {
   private static final Tier TIER = new SimpleTier(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 1250, 4.0F, 0.0F, 10, () -> Ingredient.of(DwurdySharksModItems.SHARK_TOOTH.get()));

   public SharkToothClubItem() {
      super(TIER, new Properties().attributes(createAttributes(TIER, 6.0F, -2.4F)));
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
