package com.chrisfull03.ancientwarfare3.automation.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;

public class GuiWorksiteFishFarm extends GuiWorksiteBase {

	public GuiWorksiteFishFarm(ContainerBase par1Container) {
		super(par1Container);
	}

	@Override
	public void initElements() {
		addLabels();
		addSideSelectButton();
		addBoundsAdjustButton();
		addAltControlsButton();
	}

	@Override
	public void setupElements() {

	}

}
