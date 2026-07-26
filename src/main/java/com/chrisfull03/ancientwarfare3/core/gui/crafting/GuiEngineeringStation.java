package com.chrisfull03.ancientwarfare3.core.gui.crafting;

import com.chrisfull03.ancientwarfare3.core.container.ContainerEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiEngineeringStation extends GuiContainerBase<ContainerEngineeringStation> {

	public GuiEngineeringStation(ContainerEngineeringStation container, Inventory inv, Component title) {
		super(container, 176, 192);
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
