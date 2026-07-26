package com.chrisfull03.ancientwarfare3.core.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerBackpack;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;

import java.io.IOException;

public class GuiBackpack extends GuiContainerBase<ContainerBackpack> {

	public GuiBackpack(ContainerBase container) {
		super(container, 178, 192);
		this.ySize = this.getContainer().guiHeight;
	}

	@Override
	public void initElements() {
	}

	@Override
	public void setupElements() {
	}

	@Override
	public void handleKeyboardInput() throws IOException {
		// TODO Auto-generated method stub
		super.handleKeyboardInput();
	}

	@Override
	protected boolean checkHotbarKeys(int keyCode)//this code handles whether to allow the backpack to be moved from its slot via the number keys
	{
		boolean callSuper = true;
		for (int slot = 0; slot < 9; slot++) {
			if (keyCode == this.mc.gameSettings.keyBindsHotbar[slot].getKeyCode() && slot == getContainer().backpackSlotIndex) {
				callSuper = false;
			}
		}
		return callSuper && super.checkHotbarKeys(keyCode);
	}

}
