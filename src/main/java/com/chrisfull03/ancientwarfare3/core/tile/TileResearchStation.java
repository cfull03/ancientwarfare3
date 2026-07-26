package com.chrisfull03.ancientwarfare3.core.tile;

import com.chrisfull03.ancientwarfare3.core.init.AWCoreBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class TileResearchStation extends TileOwned {
	public final ItemStackHandler bookSlot = new ItemStackHandler(1) {
		@Override
		protected void onContentsChanged(int slot) {
			setChanged();
		}
	};
	public final ItemStackHandler resourceSlots = new ItemStackHandler(9) {
		@Override
		protected void onContentsChanged(int slot) {
			setChanged();
		}
	};

	public TileResearchStation(BlockPos pos, BlockState state) {
		super(AWCoreBlockEntities.RESEARCH_STATION.get(), pos, state);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.put("bookInventory", bookSlot.serializeNBT(registries));
		tag.put("resourceInventory", resourceSlots.serializeNBT(registries));
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		if (tag.contains("bookInventory")) {
			bookSlot.deserializeNBT(registries, tag.getCompound("bookInventory"));
		}
		if (tag.contains("resourceInventory")) {
			resourceSlots.deserializeNBT(registries, tag.getCompound("resourceInventory"));
		}
	}

	public void dropContents() {
		if (level == null || level.isClientSide) {
			return;
		}
		dropHandler(bookSlot);
		dropHandler(resourceSlots);
	}

	private void dropHandler(ItemStackHandler handler) {
		for (int i = 0; i < handler.getSlots(); i++) {
			ItemStack stack = handler.getStackInSlot(i);
			if (!stack.isEmpty()) {
				net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
			}
		}
	}
}
