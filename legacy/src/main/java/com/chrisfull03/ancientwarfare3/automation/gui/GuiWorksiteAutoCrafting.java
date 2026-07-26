package com.chrisfull03.ancientwarfare3.automation.gui;

import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteAutoCrafting;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.crafting.ResearchCraftingElement;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Button;

public class GuiWorksiteAutoCrafting extends GuiContainerBase<ContainerWorksiteAutoCrafting> {

	public GuiWorksiteAutoCrafting(ContainerBase par1Container) {
		super(par1Container, 176, 216);
	}

	@Override
	public void initElements() {
		ResearchCraftingElement research = new ResearchCraftingElement(this, getContainer().containerCrafting, 0, 0);
		addGuiElement(research);

		Button button = new Button(143 - 18, 44, 36, 12, "guistrings.automation.craft") {
			@Override
			protected void onPressed() {
				getContainer().craft();
			}
		};
		addGuiElement(button);
	}

	@Override
	public void setupElements() {

	}
}
