package com.dwurdy.sharks.entity;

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

   /** For an animal that follows a player holding food: Minecraft asks it from how far away it notices. */
   static AttributeSupplier.Builder temptedSwimmer(double speed, double health, double damage, double sight) {
      return swimmer(speed, health, damage, sight).add(Attributes.TEMPT_RANGE, 10.0);
   }

   static AttributeSupplier.Builder walker(double speed, double health, double damage, double sight) {
      return Mob.createMobAttributes()
         .add(Attributes.MOVEMENT_SPEED, speed)
         .add(Attributes.MAX_HEALTH, health)
         .add(Attributes.ATTACK_DAMAGE, damage)
         .add(Attributes.FOLLOW_RANGE, sight);
   }
}
