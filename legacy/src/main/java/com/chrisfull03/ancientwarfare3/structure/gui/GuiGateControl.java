package com.chrisfull03.ancientwarfare3.structure.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Button;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerGateControl;

public class GuiGateControl extends GuiContainerBase<ContainerGateControl> {

	public GuiGateControl(ContainerBase container) {
		this(container, 55 + 8 + 8, 12 + 8 + 8);
	}

	public GuiGateControl(ContainerBase container, int xSize, int ySize) {
		super(container, xSize, ySize);
	}

	@Override
	public void initElements() {
		Button button = new Button(8, 8, 55, 12, "guistrings.gate.repack") {
			@Override
			protected void onPressed() {
				getContainer().repackGate();
				closeGui();
			}
		};
		addGuiElement(button);
	}

	@Override
	public void setupElements() {

	}

}
