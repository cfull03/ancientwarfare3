package com.chrisfull03.ancientwarfare3.vehicle;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import com.chrisfull03.ancientwarfare3.vehicle.init.AWVehicleItems;

public class AWVehicleTab extends CreativeTabs {
	public AWVehicleTab() {
		super("tabs.vehicles");
	}

	@Override
	public ItemStack getTabIconItem() {
		return new ItemStack(AWVehicleItems.SPAWNER);
	}
}
