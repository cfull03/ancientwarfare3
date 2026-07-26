package com.chrisfull03.ancientwarfare3.automation.tile.warehouse2;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWarehouseStorage;
import com.chrisfull03.ancientwarfare3.core.inventory.ItemQuantityMap;

import java.util.List;

public interface IWarehouseStorageTile {

	int getStorageAdditionSize();

	void onWarehouseInventoryUpdated(TileWarehouseBase warehouse);

	List<WarehouseStorageFilter> getFilters();

	void setFilters(List<WarehouseStorageFilter> filters);

	void addItems(ItemQuantityMap map);

	int getQuantityStored(ItemStack filter);

	int getAvailableSpaceFor(ItemStack filter);

	int extractItem(ItemStack filter, int amount);

	int insertItem(ItemStack filter, int amount);

	void addViewer(ContainerWarehouseStorage containerWarehouseStorage);

	void removeViewer(ContainerWarehouseStorage containerWarehouseStorage);

	void handleSlotClick(EntityPlayer player, ItemStack item, boolean isShiftClick, boolean isRightClick);

	ItemStack tryAdd(ItemStack stack);

}
