package com.chrisfull03.ancientwarfare3.structure.gui;

import net.minecraft.client.Minecraft;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Button;
import com.chrisfull03.ancientwarfare3.core.gui.elements.GuiElement;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Label;

public class GuiStructureIncorrectName extends GuiContainerBase {

	private final GuiStructureScanner parent;

	public GuiStructureIncorrectName(GuiStructureScanner parent) {
		super(parent.getContainer(), 256, 60);
		this.parent = parent;
		this.shouldCloseOnVanillaKeys = false;
	}

	@Override
	public void initElements() {
		Label label = new Label(8, 8, "guistrings.invalid_name");
		addGuiElement(label);
		label = new Label(8, 18, "guistrings.please_select_valid_name");
		addGuiElement(label);

		Button button = new Button((256 - 55) / 2, 28, 55, 12, "guistrings.done");
		button.addNewListener(new Listener(Listener.MOUSE_UP) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				Minecraft.getMinecraft().displayGuiScreen(parent);
				return true;
			}
		});
		addGuiElement(button);
	}

	@Override
	public void setupElements() {

	}

}
