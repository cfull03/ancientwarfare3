package com.chrisfull03.ancientwarfare3.automation.gui;

import com.chrisfull03.ancientwarfare3.automation.container.ContainerWarehouseCraftingStation;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.crafting.ResearchCraftingElement;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Label;

import java.awt.*;

public class GuiWarehouseCraftingStation extends GuiContainerBase<ContainerWarehouseCraftingStation> {

	public GuiWarehouseCraftingStation(ContainerBase par1Container) {
		super(par1Container, 176, 154);
	}

	@Override
	public void initElements() {
		ResearchCraftingElement research = new ResearchCraftingElement(this, getContainer().containerCrafting, 0, 0);
		addGuiElement(research);

		if (getContainer().tileEntity.getWarehouse() == null) {
			Label missingWarehouse = new Label(30, 61, "Missing Warehouse below").setColor(Color.RED.getRGB()).setShadow(false);
			addGuiElement(missingWarehouse);
		}
	}

	@Override
	public void setupElements() {

	}

}
