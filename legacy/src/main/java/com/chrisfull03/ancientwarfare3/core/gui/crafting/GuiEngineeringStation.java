package com.chrisfull03.ancientwarfare3.core.gui.crafting;

import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.core.container.ContainerEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;

public class GuiEngineeringStation extends GuiContainerBase<ContainerEngineeringStation> {

	public GuiEngineeringStation(ContainerBase par1Container) {
		super(par1Container, 176, 192);
	}

	@Override
	public void initElements() {
		ResearchCraftingElement research = new ResearchCraftingElement(this, getContainer().containerCrafting, 0, 0);
		addGuiElement(research);
	}

	@Override
	public void setupElements() {

	}

}
