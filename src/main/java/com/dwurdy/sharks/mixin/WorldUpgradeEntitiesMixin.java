package com.dwurdy.sharks.mixin;

import com.dwurdy.sharks.compat.WorldUpgradeIds;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V1470;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tells Minecraft's world upgrade that the sharks exist.
 *
 * <p>The upgrade only understands entities from its own list. One unknown entity makes it skip every entity of that
 * chunk, vanilla ones included: names turn into raw JSON, and armor, held items and item frames come out empty. There is
 * no event for this and the lists are built before mods load, so a mixin is the only way in.
 *
 * <p>The place matters. A longer list is a different type to the upgrade, so ids may only be added in a version where
 * vanilla itself adds some and registers an {@code AddNewChoices} fix. 1470 is the first one for entities (1.13) and
 * later versions copy its list. In version 1460, which has no such fix, data from before 1.13 makes the upgrade throw,
 * and on Minecraft 1.21.1 every later upgrade of that kind waits forever.
 */
@Mixin(V1470.class)
abstract class WorldUpgradeEntitiesMixin {
   @Shadow
   protected static void registerMob(Schema schema, Map<String, Supplier<TypeTemplate>> map, String name) {
      throw new AssertionError();
   }

   @Inject(method = "registerEntities", at = @At("RETURN"))
   private void dwurdysharks$addEntities(Schema schema, CallbackInfoReturnable<Map<String, Supplier<TypeTemplate>>> result) {
      WorldUpgradeIds.ENTITIES.forEach(id -> registerMob(schema, result.getReturnValue(), id));
      WorldUpgradeIds.BENS_ENTITIES.forEach(id -> registerMob(schema, result.getReturnValue(), id));
   }
}
