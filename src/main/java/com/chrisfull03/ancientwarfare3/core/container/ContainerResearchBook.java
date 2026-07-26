package com.chrisfull03.ancientwarfare3.core.container;

import com.chrisfull03.ancientwarfare3.core.init.AWCoreMenus;
import net.minecraft.world.entity.player.Inventory;

public class ContainerResearchBook extends ContainerBase {
	public ContainerResearchBook(int containerId, Inventory playerInventory) {
		super(AWCoreMenus.RESEARCH_BOOK.get(), containerId, playerInventory);
		addPlayerSlots();
	}
}
