package net.mcreator.sharks.procedures;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * Items a shark hands out while it is alive. They come from loot tables so a data pack can change them:
 * {@code dwurdysharks:gameplay/feeding/<species>} and {@code dwurdysharks:gameplay/kills/<species>}.
 * A species without a table gives nothing.
 */
public final class SharkLootProcedure {
   private SharkLootProcedure() {
   }

   /** What a player gets for feeding {@code shark} a bucket. */
   public static void dropFeedingReward(ServerLevel level, LivingEntity shark) {
      drop(level, shark, "feeding", new LootParams.Builder(level)
         .withParameter(LootContextParams.ORIGIN, shark.position())
         .withParameter(LootContextParams.THIS_ENTITY, shark)
         .create(LootContextParamSets.GIFT));
   }

   /** What {@code shark} leaves behind after killing {@code victim}, on top of the victim's own drops. */
   public static void dropKillTrophy(Entity shark, Entity victim, DamageSource source) {
      if (shark.level() instanceof ServerLevel level) {
         drop(level, shark, "kills", new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, victim.position())
            .withParameter(LootContextParams.THIS_ENTITY, victim)
            .withParameter(LootContextParams.DAMAGE_SOURCE, source)
            .withParameter(LootContextParams.ATTACKING_ENTITY, shark)
            .create(LootContextParamSets.ENTITY));
      }
   }

   private static void drop(ServerLevel level, Entity shark, String occasion, LootParams params) {
      String species = BuiltInRegistries.ENTITY_TYPE.getKey(shark.getType()).getPath();
      LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,
         ResourceLocation.fromNamespaceAndPath("dwurdysharks", "gameplay/" + occasion + "/" + species)));
      for (ItemStack stack : table.getRandomItems(params)) {
         ItemEntity item = new ItemEntity(level, shark.getX(), shark.getY(), shark.getZ(), stack);
         item.setPickUpDelay(10);
         level.addFreshEntity(item);
      }
   }
}
