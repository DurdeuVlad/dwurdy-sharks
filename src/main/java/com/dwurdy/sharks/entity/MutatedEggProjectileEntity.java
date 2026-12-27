package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.init.DwurdySharksModEntities;
import com.dwurdy.sharks.init.DwurdySharksModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A thrown mutated egg. A shark minion hatches where it lands. */
public class MutatedEggProjectileEntity extends ThrowableItemProjectile {
   private static final Direction[] SIDES = {Direction.UP, Direction.EAST, Direction.SOUTH, Direction.DOWN, Direction.WEST, Direction.NORTH};

   public MutatedEggProjectileEntity(EntityType<MutatedEggProjectileEntity> type, Level level) {
      super(type, level);
   }

   public MutatedEggProjectileEntity(Level level, LivingEntity thrower, ItemStack egg) {
      super(DwurdySharksModEntities.MUTATED_EGG_PROJECTILE.get(), thrower, level, egg);
   }

   @Override
   protected Item getDefaultItem() {
      return DwurdySharksModItems.MUTATED_EGG.get();
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level() instanceof ServerLevel level) {
         level.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getY(), this.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
      }
   }

   @Override
   protected void onHit(HitResult hit) {
      super.onHit(hit);
      if (this.level() instanceof ServerLevel level && !this.isRemoved()) {
         BlockPos pos = hit instanceof EntityHitResult victim ? victim.getEntity().blockPosition()
            : hit instanceof BlockHitResult ground ? this.freeSpaceBeside(ground.getBlockPos().relative(ground.getDirection())) : this.blockPosition();
         this.hatch(level, pos);
         this.discard();
      }
   }

   private BlockPos freeSpaceBeside(BlockPos landed) {
      if (this.isFree(landed)) {
         return landed;
      }
      for (Direction side : SIDES) {
         if (this.isFree(landed.relative(side))) {
            return landed.relative(side);
         }
      }
      return landed;
   }

   private boolean isFree(BlockPos pos) {
      return this.level().getBlockState(pos).getCollisionShape(this.level(), pos).isEmpty();
   }

   private void hatch(ServerLevel level, BlockPos pos) {
      SharkMinionEntity minion = DwurdySharksModEntities.SHARK_MINION.get().spawn(level, pos, EntitySpawnReason.MOB_SUMMONED);
      level.playSound(null, pos, SoundEvents.TURTLE_EGG_BREAK, SoundSource.NEUTRAL, 0.25F, 1.0F);
      if (minion != null) {
         level.sendParticles(ParticleTypes.ENCHANTED_HIT, minion.getX(), minion.getY() + 0.5, minion.getZ(), 5, 0.1, 0.1, 0.1, 0.5);
      }
   }
}
