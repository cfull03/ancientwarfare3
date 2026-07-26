package com.chrisfull03.ancientwarfare3.automation.tile.warehouse2;

public final class TileWarehouseStorageMedium extends TileWarehouseStorage {

	public TileWarehouseStorageMedium() {

	}

	@Override
	public int getStorageAdditionSize() {
		return 2 * super.getStorageAdditionSize();
	}
}
