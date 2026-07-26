package com.chrisfull03.ancientwarfare3.core.tile;

import com.chrisfull03.ancientwarfare3.core.container.ContainerEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class TileEngineeringStation extends TileOwned implements MenuProvider {
	public final CraftingRecipeMemory craftingRecipeMemory = new CraftingRecipeMemory(this);

	public final ItemStackHandler extraSlots = new ItemStackHandler(18) {
		@Override
		protected void onContentsChanged(int slot) {
			setChanged();
		}
	};

	public TileEngineeringStation(BlockPos pos, BlockState state) {
		super(AWCoreBlockEntities.ENGINEERING_STATION.get(), pos, state);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		craftingRecipeMemory.writeToNBT(tag, registries);
		tag.put("extraInventory", extraSlots.serializeNBT(registries));
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		craftingRecipeMemory.readFromNBT(tag, registries);
		if (tag.contains("extraInventory")) {
			extraSlots.deserializeNBT(registries, tag.getCompound("extraInventory"));
		}
	}

	public void dropContents() {
		if (level == null || level.isClientSide) {
			return;
		}
		craftingRecipeMemory.dropInventory();
		for (int i = 0; i < extraSlots.getSlots(); i++) {
			ItemStack stack = extraSlots.getStackInSlot(i);
			if (!stack.isEmpty()) {
				net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
			}
		}
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("block.ancientwarfare.engineering_station");
	}

	@Nullable
	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
		return new ContainerEngineeringStation(containerId, playerInventory, this);
	}
}
