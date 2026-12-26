package net.mcreator.sharks.entity;

import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** The magic shark a thalassoger sends out. */
public class SeekerSharkProjectileEntity extends HomingProjectile {
   private static final float SPREAD = 12.0F;

   public SeekerSharkProjectileEntity(EntityType<SeekerSharkProjectileEntity> type, Level level) {
      super(type, level, 1);
   }

   public static SeekerSharkProjectileEntity shoot(LivingEntity shooter, LivingEntity target) {
      SeekerSharkProjectileEntity shark = aim(new SeekerSharkProjectileEntity(DwurdySharksModEntities.SEEKER_SHARK_PROJECTILE.get(), shooter.level()), shooter, 0.0);
      double dx = target.getX() - shooter.getX();
      double dy = target.getEyeY() - 1.1 - shark.getY();
      double dz = target.getZ() - shooter.getZ();
      // Aims higher the further away the target is, to make up for the fall.
      shark.shoot(dx, dy + Math.hypot(dx, dz) * 0.2F, dz, 1.0F, SPREAD);
      shooter.level().addFreshEntity(shark);
      float pitch = 1.0F / (shooter.level().getRandom().nextFloat() * 0.5F + 1.0F);
      shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1.0F, pitch);
      return shark;
   }

   @Override
   protected boolean mayHunt(LivingEntity candidate) {
      return !(candidate instanceof Raider);
   }

   /** Its bite is magic, credited to the thalassoger, and stopped by a raised shield. */
   @Override
   protected void onVictimHit(Entity victim) {
      if (victim instanceof LivingEntity living && !living.isBlocking()) {
         living.hurt(living.damageSources().indirectMagic(this, this.getOwner()), DwurdySharksConfig.SEEKER_SHARK_DAMAGE.get().floatValue());
      }
   }

   @Override
   protected Item looks() {
      return DwurdySharksModItems.MAELSTROM.get();
   }
}
