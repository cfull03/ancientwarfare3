package com.chrisfull03.ancientwarfare3.core.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerInfoTool;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Label;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

/**
 * Info tool GUI — click a slot to print stack info (AW2 {@code GuiInfoTool}).
 */
public class GuiInfoTool extends GuiContainerBase<ContainerInfoTool> {
	public GuiInfoTool(ContainerInfoTool container, Inventory inv, Component title) {
		super(container, 176, container.guiHeight);
	}

	@Override
	public void initElements() {
		addGuiElement(new Label(2, -10, "guistrings.info_tool.click_to_print_stack_info"));
	}

	@Override
	public void setupElements() {
		// noop
	}

	@Override
	protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
		getContainer().printItemInfo(slotId);
	}
}
