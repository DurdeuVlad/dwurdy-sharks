package com.dwurdy.sharks.block;

import com.dwurdy.sharks.utils.SharkAnimations;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
      controllers.add(new AnimationController<>("controller", 0, state -> this.isIdle() ? state.setAndContinue(IDLE) : PlayState.STOP));
      controllers.add(new AnimationController<>("procedurecontroller", 0, this::playOnce));
   }

   private boolean isIdle() {
      return this.getBlockState().getValue(AnimatedBlock.ANIMATION) == 0;
   }

   private PlayState playOnce(AnimationTest<AnimatedBlockEntity> state) {
      if (this.isIdle()) {
         this.playing = false;
         return PlayState.STOP;
      }
      AnimationController<AnimatedBlockEntity> controller = state.controller();
      if (!this.playing || SharkAnimations.isStopped(controller)) {
         if (!this.playing) {
            controller.reset();
         }
         controller.setAnimation(ONCE);
         if (SharkAnimations.isStopped(controller)) {
            // Played to the end: back to the idle animation, for this player only. A block that was removed in the last moment
            // is still drawn once, and must not come back as a ghost.
            if (this.level.getBlockState(this.worldPosition) == this.getBlockState()) {
               this.level.setBlock(this.worldPosition, this.getBlockState().setValue(AnimatedBlock.ANIMATION, 0), Block.UPDATE_ALL);
            }
            controller.reset();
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
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
      if (!this.tryLoadLootTable(input)) {
         ContainerHelper.loadAllItems(input, this.items);
      }
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      if (!this.trySaveLootTable(output)) {
         ContainerHelper.saveAllItems(output, this.items);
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
