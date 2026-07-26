package com.chrisfull03.ancientwarfare3.structure.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerSpawnerAdvancedInventoryBase;

public class GuiSpawnerAdvancedInventory extends GuiContainerBase {

	public GuiSpawnerAdvancedInventory(ContainerBase par1Container) {
		super(par1Container);
	}

	@Override
	public void initElements() {

	}

	@Override
	public void setupElements() {

	}

	@Override
	protected boolean onGuiCloseRequested() {
		((ContainerSpawnerAdvancedInventoryBase) inventorySlots).sendSettingsToServer();
		return true;
	}

}
