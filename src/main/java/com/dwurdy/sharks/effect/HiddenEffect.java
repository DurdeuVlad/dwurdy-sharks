package com.dwurdy.sharks.effect;

import com.dwurdy.sharks.client.ClientExtensions;
import java.util.function.Consumer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;

/** An effect that is bookkeeping, not something the player should see. */
abstract class HiddenEffect extends MobEffect {
   HiddenEffect(MobEffectCategory category, int color) {
      super(category, color);
   }

   @Override
   public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
      consumer.accept(ClientExtensions.HIDDEN_EFFECT);
   }
}
