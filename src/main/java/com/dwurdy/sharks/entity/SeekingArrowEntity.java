package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The arrow of the maelstrom bow. */
public class SeekingArrowEntity extends HomingProjectile {
   private static final double DAMAGE = 12.0;
   private static final int KNOCKBACK = 2;
   private static final float SPEED_AT_FULL_DRAW = 4.0F;

   public SeekingArrowEntity(EntityType<SeekingArrowEntity> type, Level level) {
      super(type, level, KNOCKBACK);
   }

   /** @param power how far the bow was drawn, from 0 to 1
    *  @param bow the bow, for its enchantments */
   public static SeekingArrowEntity shoot(LivingEntity shooter, float power, ItemStack bow) {
      SeekingArrowEntity arrow = aim(new SeekingArrowEntity(DwurdySharksModEntities.SEEKING_ARROW.get(), shooter.level()), shooter, DAMAGE);
      Vec3 view = shooter.getViewVector(1.0F);
      arrow.shoot(view.x, view.y, view.z, power * SPEED_AT_FULL_DRAW, 0.0F);
      arrow.pickup = Pickup.DISALLOWED;
      int powerLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, bow);
      if (powerLevel > 0) {
         arrow.setBaseDamage(DAMAGE + 0.5 * powerLevel + 0.5);
      }
      arrow.setKnockback(KNOCKBACK + EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, bow));
      if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, bow) > 0) {
         arrow.setSecondsOnFire(100);
      }
      shooter.level().addFreshEntity(arrow);
      float pitch = 1.0F / (shooter.level().getRandom().nextFloat() * 0.5F + 1.0F) + power;
      shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), SoundEvents.CONDUIT_DEACTIVATE, SoundSource.PLAYERS, 1.0F, pitch);
      return arrow;
   }

   @Override
   protected Item looks() {
      return DwurdySharksModItems.MAELSTROM_BOW.get();
   }
}
