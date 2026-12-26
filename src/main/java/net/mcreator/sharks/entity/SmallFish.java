package net.mcreator.sharks.entity;

import net.mcreator.sharks.entity.behavior.Dryout;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** The little ones that swim with the sharks. They don't bite, and nothing bumps into them. */
public abstract class SmallFish extends SwimmingAnimal {
   protected SmallFish(EntityType<? extends SmallFish> type, Level level, int experience) {
      super(type, level, experience);
   }

   @Override
   protected void behave() {
      Dryout.tick(this);
   }

   @Override
   public boolean hasBiteAnimation() {
      return false;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected void doPush(Entity other) {
   }

   @Override
   protected void pushEntities() {
   }
}
