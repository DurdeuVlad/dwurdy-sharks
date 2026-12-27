package com.dwurdy.sharks.effect;

import net.minecraft.world.entity.LivingEntity;

/** An effect that does something when it runs out or is taken away. */
public interface HasEnding {
   void onEnd(LivingEntity entity);
}
