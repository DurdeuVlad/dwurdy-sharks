package net.mcreator.sharks.item;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Food that can be eaten on a full stomach, may do something extra and may leave its bowl or bucket behind. */
public class MealItem extends Item {
   private final UseAnim animation;
   @Nullable
   private final Item container;
   @Nullable
   private final Supplier<MobEffectInstance> effect;

   public MealItem(Properties properties, UseAnim animation, @Nullable Item container, @Nullable Supplier<MobEffectInstance> effect) {
      super(properties);
      this.animation = animation;
      this.container = container;
      this.effect = effect;
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return this.animation;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      InteractionResultHolder<ItemStack> result = super.use(level, player, hand);
      player.startUsingItem(hand);
      return result;
   }

   @Override
   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
      ItemStack left = super.finishUsingItem(stack, level, eater);
      if (this.effect != null && !level.isClientSide()) {
         eater.addEffect(this.effect.get());
      }
      if (this.container == null) {
         return left;
      }

      ItemStack empty = new ItemStack(this.container);
      if (left.isEmpty()) {
         return empty;
      }
      if (eater instanceof Player player && !player.getAbilities().instabuild && !player.getInventory().add(empty)) {
         player.drop(empty, false);
      }
      return left;
   }
}
