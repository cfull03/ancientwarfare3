package com.chrisfull03.ancientwarfare3.automation.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;

public class GuiWorksiteCropFarm extends GuiWorksiteBase {

	public GuiWorksiteCropFarm(ContainerBase par1Container) {
		super(par1Container);
	}

	@Override
	public void initElements() {
		addLabels();
		addSideSelectButton();
		addBoundsAdjustButton();
	}

	@Override
	public void setupElements() {

	}

}
