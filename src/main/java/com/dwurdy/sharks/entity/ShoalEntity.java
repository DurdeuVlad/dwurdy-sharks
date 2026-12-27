package com.dwurdy.sharks.entity;

import com.dwurdy.sharks.init.DwurdySharksModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

/** What spawns in the sea instead of single sardines: it becomes a handful of them at once. */
public class ShoalEntity extends PathfinderMob {
   private static final Vec3i[] PLACES = {
      new Vec3i(1, 0, 0), new Vec3i(0, 1, 0), new Vec3i(0, 0, 1), new Vec3i(1, 1, 0), new Vec3i(0, 1, 1), new Vec3i(1, 0, 1)
   };

   public ShoalEntity(EntityType<ShoalEntity> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes();
   }

   /** Not in {@code finalizeSpawn}: the game still adds the entity to the world after that and complains if it is gone. */
   @Override
   public void tick() {
      if (this.level() instanceof ServerLevel level) {
         for (Vec3i place : PLACES) {
            BlockPos beside = this.blockPosition().offset(place);
            BlockPos pos = level.getFluidState(beside).is(FluidTags.WATER) ? beside : this.blockPosition();
            DwurdySharksModEntities.SARDINE.get().spawn(level, pos, EntitySpawnReason.MOB_SUMMONED);
         }
         this.discard();
      }
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader level) {
      return level.isUnobstructed(this);
   }
}
