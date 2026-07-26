package com.chrisfull03.ancientwarfare3.core.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerBackpack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * AW2-styled backpack GUI ({@link GuiContainerBase} background + slot frames).
 */
public class GuiBackpack extends GuiContainerBase<ContainerBackpack> {
	public GuiBackpack(ContainerBackpack container, Inventory inv, Component title) {
		super(container, 178, container.guiHeight);
	}

	@Override
	public void initElements() {
	}

	@Override
	public void setupElements() {
	}

	@Override
	protected boolean checkHotbarKeyPressed(int keyCode, int scanCode) {
		int backpackSlot = getContainer().backpackSlotIndex;
		if (backpackSlot >= 0 && backpackSlot < 9) {
			if (minecraft.options.keyHotbarSlots[backpackSlot].matches(keyCode, scanCode)) {
				return false;
			}
		}
		return super.checkHotbarKeyPressed(keyCode, scanCode);
	}
}
