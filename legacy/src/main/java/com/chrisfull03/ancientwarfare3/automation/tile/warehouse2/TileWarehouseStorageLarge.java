package com.chrisfull03.ancientwarfare3.automation.tile.warehouse2;

public final class TileWarehouseStorageLarge extends TileWarehouseStorage {

	public TileWarehouseStorageLarge() {

	}

	@Override
	public int getStorageAdditionSize() {
		return 3 * super.getStorageAdditionSize();
	}
}
