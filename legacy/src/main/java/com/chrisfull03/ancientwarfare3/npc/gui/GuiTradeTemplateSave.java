package com.chrisfull03.ancientwarfare3.npc.gui;

import net.minecraft.client.Minecraft;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Button;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Checkbox;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Label;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Text;

public class GuiTradeTemplateSave extends GuiContainerBase {
	private final GuiNpcFactionTradeSetup parent;
	private Label statusMessage;
	private int statusTicks = 0;

	GuiTradeTemplateSave(GuiNpcFactionTradeSetup parent) {
		super(parent.getContainer(), 320, 240);
		this.parent = parent;
	}

	@Override
	public void initElements() {
		addGuiElement(new Label(6, 6, "guistrings.template_name"));
		Text templateName = new Text(80, 4, 60, "", this);
		addGuiElement(templateName);
		Checkbox factionSpecific = new Checkbox(145, 4, 12, 12, "guistrings.template_faction_specific");
		addGuiElement(factionSpecific);
		addGuiElement(new Button(6, 18, 100, 12, "guistrings.save_template") {
			@Override
			protected void onPressed() {
				parent.getContainer().saveTradeTemplate(templateName.getText(), factionSpecific.checked());
				statusMessage.setText("Template Saved");
				statusTicks = 60;
				super.onPressed();
			}
		});
		statusMessage = new Label(110, 18, "");
		addGuiElement(statusMessage);
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (statusTicks > 0) {
			statusTicks--;
		}
		statusMessage.setVisible(statusTicks > 0);
	}

	@Override
	public void setupElements() {
		//noop
	}

	@Override
	protected boolean onGuiCloseRequested() {
		Minecraft.getMinecraft().displayGuiScreen(parent);
		return false;
	}
}
