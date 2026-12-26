package net.mcreator.sharks.entity.ai;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

/** Hunts everything in an entity type tag, with a single search however long the list is. Data packs can change the tag. */
public class HuntPreyGoal extends NearestAttackableTargetGoal<LivingEntity> {
   public HuntPreyGoal(Mob mob, TagKey<EntityType<?>> prey) {
      super(mob, LivingEntity.class, 10, true, true, candidate -> candidate.getType().is(prey));
   }
}
