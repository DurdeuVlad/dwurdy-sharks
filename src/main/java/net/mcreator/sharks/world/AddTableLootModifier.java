package net.mcreator.sharks.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

/**
 * Forge 1.20.1 port of NeoForge's {@code neoforge:add_table}: rolls another loot table on top of the
 * matched one, so chests keep whatever vanilla, data packs and other mods put in them.
 */
public class AddTableLootModifier extends LootModifier {
   public static final Codec<AddTableLootModifier> CODEC = RecordCodecBuilder.create(
      instance -> codecStart(instance)
         .and(ResourceLocation.CODEC.fieldOf("table").forGetter(modifier -> modifier.table))
         .apply(instance, AddTableLootModifier::new)
   );
   private final ResourceLocation table;

   public AddTableLootModifier(LootItemCondition[] conditions, ResourceLocation table) {
      super(conditions);
      this.table = table;
   }

   // getRandomItemsRaw skips the global loot modifiers, which would otherwise run a second time on the same loot.
   @SuppressWarnings("deprecation")
   @Override
   protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
      context.getResolver().getLootTable(this.table).getRandomItemsRaw(context, generatedLoot::add);
      return generatedLoot;
   }

   @Override
   public Codec<? extends IGlobalLootModifier> codec() {
      return CODEC;
   }
}
