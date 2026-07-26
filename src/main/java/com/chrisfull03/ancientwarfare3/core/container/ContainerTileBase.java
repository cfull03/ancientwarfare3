package com.chrisfull03.ancientwarfare3.core.container;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

public abstract class ContainerTileBase<T extends BlockEntity> extends ContainerBase {
	public final T tileEntity;

	@SuppressWarnings("unchecked")
	protected ContainerTileBase(@Nullable MenuType<?> type, int containerId, Inventory playerInventory, BlockPos pos) {
		super(type, containerId, playerInventory);
		BlockEntity be = player.level().getBlockEntity(pos);
		if (be == null) {
			throw new IllegalArgumentException("Tile is null at " + pos);
		}
		this.tileEntity = (T) be;
	}

	protected ContainerTileBase(@Nullable MenuType<?> type, int containerId, Inventory playerInventory, T tile) {
		super(type, containerId, playerInventory);
		this.tileEntity = tile;
	}

	@Override
	public boolean stillValid(Player player) {
		return !tileEntity.isRemoved()
				&& player.distanceToSqr(tileEntity.getBlockPos().getCenter()) <= 64.0D;
	}
}
