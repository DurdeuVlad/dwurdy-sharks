package net.mcreator.sharks.block;

import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Plays the animations of an {@link AnimatedBlock}. Hoppers can fill its nine slots, and worlds hold items in them, so they stay. */
public class AnimatedBlockEntity extends RandomizableContainerBlockEntity implements GeoBlockEntity, WorldlyContainer {
   private static final int SLOTS = 9;
   private static final int[] ALL_SLOTS = IntStream.range(0, SLOTS).toArray();
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("0");
   private static final RawAnimation ONCE = RawAnimation.begin().thenPlay("1");
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final Component title;
   private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
   private boolean playing;

   public AnimatedBlockEntity(BlockEntityType<AnimatedBlockEntity> type, BlockPos pos, BlockState state, Component title) {
      super(type, pos, state);
      this.title = title;
   }

   // ---- animation, on the client ----

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>(this, "controller", 0, state -> this.isIdle() ? state.setAndContinue(IDLE) : PlayState.STOP));
      controllers.add(new AnimationController<>(this, "procedurecontroller", 0, this::playOnce));
   }

   private boolean isIdle() {
      return this.getBlockState().getValue(AnimatedBlock.ANIMATION) == 0;
   }

   private PlayState playOnce(AnimationState<AnimatedBlockEntity> state) {
      if (this.isIdle()) {
         this.playing = false;
         return PlayState.STOP;
      }
      AnimationController<AnimatedBlockEntity> controller = state.getController();
      if (!this.playing || controller.getAnimationState() == AnimationController.State.STOPPED) {
         if (!this.playing) {
            controller.forceAnimationReset();
         }
         controller.setAnimation(ONCE);
         if (controller.getAnimationState() == AnimationController.State.STOPPED) {
            // Played to the end: back to the idle animation, for this player only. A block that was removed in the last moment
            // is still drawn once, and must not come back as a ghost.
            if (this.level.getBlockState(this.worldPosition) == this.getBlockState()) {
               this.level.setBlock(this.worldPosition, this.getBlockState().setValue(AnimatedBlock.ANIMATION, 0), Block.UPDATE_ALL);
            }
            controller.forceAnimationReset();
         }
      }
      this.playing = true;
      return PlayState.CONTINUE;
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   // ---- storage ----

   @Override
   protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
      if (!this.tryLoadLootTable(tag)) {
         ContainerHelper.loadAllItems(tag, this.items, registries);
      }
   }

   @Override
   protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      if (!this.trySaveLootTable(tag)) {
         ContainerHelper.saveAllItems(tag, this.items, registries);
      }
   }

   @Override
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
      return this.saveWithFullMetadata(registries);
   }

   @Override
   public int getContainerSize() {
      return SLOTS;
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   @Override
   protected void setItems(NonNullList<ItemStack> items) {
      this.items = items;
   }

   @Override
   public int[] getSlotsForFace(Direction side) {
      return ALL_SLOTS;
   }

   @Override
   public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
      return this.canPlaceItem(slot, stack);
   }

   @Override
   public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
      return true;
   }

   @Override
   protected Component getDefaultName() {
      return this.title;
   }

   @Override
   protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
      return new ChestMenu(MenuType.GENERIC_9x1, id, inventory, this, 1);
   }
}
