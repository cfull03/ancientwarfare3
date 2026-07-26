package com.chrisfull03.ancientwarfare3.core.container;

import com.chrisfull03.ancientwarfare3.core.init.AWCoreMenus;
import net.minecraft.world.entity.player.Inventory;

public class ContainerManual extends ContainerBase {
	public ContainerManual(int containerId, Inventory playerInventory) {
		super(AWCoreMenus.MANUAL.get(), containerId, playerInventory);
	}
}
