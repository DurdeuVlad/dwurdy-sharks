package net.mcreator.sharks.procedures;

import net.mcreator.sharks.DwurdySharksMod;
import net.mcreator.sharks.entity.GreaterAxodileEntity;
import net.mcreator.sharks.entity.RollParticleEntity;
import net.mcreator.sharks.init.DwurdySharksModEntities;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;

public class GreaterAxodileOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double Chain = 0.0;
         double ChainWait = 0.0;
         double vx = 0.0;
         double vy = 0.0;
         double vz = 0.0;
         double dis = 0.0;
         if (entity.onGround()) {
            if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) != null) {
               entity.getPersistentData().putDouble("IA", entity.getPersistentData().getDoubleOr("IA", 0.0) + 1.0);
            }

            if (entity.getPersistentData().getDoubleOr("IA", 0.0) == 20.0) {
               Chain = 5.0;

               for (int index0 = 0; index0 < (int)Chain; index0++) {
                  DwurdySharksMod.queueServerWork((int)ChainWait, () -> {
                     if (entity instanceof LivingEntity _entityx && !_entityx.level().isClientSide()) {
                        _entityx.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.SEALING, 20, 0, true, false));
                     }
                  });
                  ChainWait += 3.0;
               }
            }

            if (entity.getPersistentData().getDoubleOr("IA", 0.0) == 60.0 && entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.SEALING, 20, 0, true, false));
            }

            if (entity.getPersistentData().getDoubleOr("IA", 0.0) == 180.0) {
               if (entity.isInWater() && !entity.onGround()) {
                  entity.stopRiding();
                  if (entity instanceof GreaterAxodileEntity) {
                     ((GreaterAxodileEntity)entity).setAnimation("empty");
                  }
               } else {
                  if (entity instanceof GreaterAxodileEntity) {
                     ((GreaterAxodileEntity)entity).setAnimation("hideshell");
                  }

                  if (entity.onGround()) {
                     if (world instanceof ServerLevel _level) {
                        RollParticleEntity ball = DwurdySharksModEntities.ROLL_PARTICLE.get()
                           .spawn(_level, entity.blockPosition(), EntitySpawnReason.MOB_SUMMONED);
                        // Another mod may refuse the spawn; then there is simply no roll this time.
                        if (ball != null && entity.startRiding(ball)) {
                           ball.setDeltaMovement(0.0, 0.0, 0.0);
                           ((GreaterAxodileEntity)entity).setAnimation("roll");
                           DwurdySharksMod.queueServerWork(300, () -> {
                              ((GreaterAxodileEntity)entity).setAnimation("empty");
                              entity.stopRiding();
                           });
                        }
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDoubleOr("IA", 0.0) == 230.0) {
               if ((entity.isInWater() || entity.onGround()) && entity.isPassenger() && entity.getVehicle() instanceof RollParticleEntity) {
                  entity.stopRiding();
               }

               if (entity instanceof GreaterAxodileEntity) {
                  ((GreaterAxodileEntity)entity).setAnimation("empty");
               }

               if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.SEALING, 20, 0, true, false));
               }
            }

            if (entity.getPersistentData().getDoubleOr("IA", 0.0) == 300.0 && entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.SEALING, 20, 0, true, false));
            }

            if (entity.getPersistentData().getDoubleOr("IA", 0.0) == 360.0) {
               entity.getPersistentData().putDouble("IA", 0.0);
            }
         }

         if (entity.isInWater() && entity instanceof GreaterAxodileEntity) {
            ((GreaterAxodileEntity)entity).setAnimation("empty");
         }

         if (EntityGriefing.isAllowed(entity)) {
            for (double height = 0.5; height <= 2.0; height += 0.5) {
               BlockPos pos = BlockPos.containing(entity.getX(), entity.getY() + height, entity.getZ());
               if (world.getBlockState(pos).is(BlockTags.ICE)) {
                  world.destroyBlock(pos, false, entity);
               }
            }
         }
      }
   }
}
