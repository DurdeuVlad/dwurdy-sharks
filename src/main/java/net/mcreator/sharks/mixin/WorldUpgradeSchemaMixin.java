package net.mcreator.sharks.mixin;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.mcreator.sharks.compat.WorldUpgradeIds;
import net.minecraft.util.datafix.schemas.V1460;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tells Minecraft's world upgrade that the sharks exist.
 *
 * <p>The upgrade only understands entities from its own list. One unknown entity makes it skip every entity of that
 * chunk, vanilla ones included: for a world of 1.20.1 that means items lose their enchantments, names and damage. There is
 * no event for this and the lists are built before mods load, so a mixin is the only way in. Every later version copies
 * the lists of this one (1.13), which is older than any world this mod can be in.
 */
@Mixin(V1460.class)
abstract class WorldUpgradeSchemaMixin {
   @Shadow
   protected static void registerMob(Schema schema, Map<String, Supplier<TypeTemplate>> map, String name) {
      throw new AssertionError();
   }

   @Shadow
   protected static void registerInventory(Schema schema, Map<String, Supplier<TypeTemplate>> map, String name) {
      throw new AssertionError();
   }

   @Inject(method = "registerEntities", at = @At("RETURN"))
   private void dwurdysharks$addEntities(Schema schema, CallbackInfoReturnable<Map<String, Supplier<TypeTemplate>>> result) {
      WorldUpgradeIds.ENTITIES.forEach(id -> registerMob(schema, result.getReturnValue(), id));
   }

   @Inject(method = "registerBlockEntities", at = @At("RETURN"))
   private void dwurdysharks$addBlockEntities(Schema schema, CallbackInfoReturnable<Map<String, Supplier<TypeTemplate>>> result) {
      WorldUpgradeIds.BLOCK_ENTITIES.forEach(id -> registerInventory(schema, result.getReturnValue(), id));
   }
}
