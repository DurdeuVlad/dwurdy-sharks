package net.mcreator.sharks.entity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForgeMod;

final class OceanAttributes {
   private OceanAttributes() {
   }

   /** Attributes of an animal that swims as fast as it moves. */
   static AttributeSupplier.Builder swimmer(double speed, double health, double damage, double sight) {
      return walker(speed, health, damage, sight).add(NeoForgeMod.SWIM_SPEED, speed);
   }

   static AttributeSupplier.Builder walker(double speed, double health, double damage, double sight) {
      return Mob.createMobAttributes()
         .add(Attributes.MOVEMENT_SPEED, speed)
         .add(Attributes.MAX_HEALTH, health)
         .add(Attributes.ATTACK_DAMAGE, damage)
         .add(Attributes.FOLLOW_RANGE, sight);
   }
}
