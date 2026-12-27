package com.dwurdy.sharks.mixin;

import com.dwurdy.sharks.compat.WorldUpgradeIds;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V1906;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Does for blocks that hold items what {@link WorldUpgradeEntitiesMixin} does for mobs. Version 1906 (1.14) is where
 * vanilla adds the barrel, with the {@code AddNewChoices} fix that a longer list needs.
 */
@Mixin(V1906.class)
abstract class WorldUpgradeContainersMixin {
   @Shadow
   protected static void registerInventory(Schema schema, Map<String, Supplier<TypeTemplate>> map, String name) {
      throw new AssertionError();
   }

   @Inject(method = "registerBlockEntities", at = @At("RETURN"))
   private void dwurdysharks$addBlockEntities(Schema schema, CallbackInfoReturnable<Map<String, Supplier<TypeTemplate>>> result) {
      WorldUpgradeIds.BLOCK_ENTITIES.forEach(id -> registerInventory(schema, result.getReturnValue(), id));
      WorldUpgradeIds.BENS_BLOCK_ENTITIES.forEach(id -> registerInventory(schema, result.getReturnValue(), id));
   }
}
