package com.chrisfull03.ancientwarfare3.automation.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Button;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;

public class GuiWorksiteQuarry extends GuiWorksiteBase {

	public GuiWorksiteQuarry(ContainerBase par1Container) {
		super(par1Container);
	}

	protected void addQuarryHeightButton() {
		Button height = new Button(108, ySize - 8 - 12, 50, 12, "guistrings.automation.height_bounds") {
			@Override
			protected void onPressed() {
				NetworkHandler.INSTANCE.openGui(player, NetworkHandler.GUI_WORKSITE_QUARRY_BOUNDS, getContainer().tileEntity.getPos());
			}
		};
		addGuiElement(height);
	}
	@Override
	public void initElements() {
		addLabels();
		addSideSelectButton();
		addBoundsAdjustButton();
		addQuarryHeightButton();
	}

	@Override
	public void setupElements() {

	}

}
