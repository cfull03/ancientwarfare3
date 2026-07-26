package com.chrisfull03.ancientwarfare3.automation.tile.warehouse2;

import net.minecraft.util.math.BlockPos;

public interface IControllerTile {

	void addControlledTile(IControlledTile tile);

	void removeControlledTile(IControlledTile tile);

	BlockPos getPosisition();

	BlockPos getWorkBoundsMin();

	BlockPos getWorkBoundsMax();
}
