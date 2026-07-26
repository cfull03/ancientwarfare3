package com.chrisfull03.ancientwarfare3.core.tile;

import com.chrisfull03.ancientwarfare3.core.init.AWCoreBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class TileEngineeringStation extends TileOwned {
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
		tag.put("extraInventory", extraSlots.serializeNBT(registries));
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		if (tag.contains("extraInventory")) {
			extraSlots.deserializeNBT(registries, tag.getCompound("extraInventory"));
		}
	}

	public void dropContents() {
		if (level == null || level.isClientSide) {
			return;
		}
		for (int i = 0; i < extraSlots.getSlots(); i++) {
			ItemStack stack = extraSlots.getStackInSlot(i);
			if (!stack.isEmpty()) {
				net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
			}
		}
	}
}
