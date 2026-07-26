package com.chrisfull03.ancientwarfare3.core.tile;

import com.chrisfull03.ancientwarfare3.core.owner.IOwnable;
import com.chrisfull03.ancientwarfare3.core.owner.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileOwned extends BlockEntity implements IOwnable {
	private Owner owner = Owner.EMPTY;

	protected TileOwned(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void setOwner(Player player) {
		this.owner = new Owner(player);
		setChanged();
	}

	@Override
	public void setOwner(Owner owner) {
		this.owner = owner == null ? Owner.EMPTY : owner;
		setChanged();
	}

	@Override
	public Owner getOwner() {
		return owner;
	}

	@Override
	public boolean isOwner(Player player) {
		return owner.getUUID().equals(player.getUUID()) || owner.getName().equals(player.getGameProfile().getName());
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		owner.serializeToNBT(tag);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		owner = Owner.deserializeFromNBT(tag);
	}
}
