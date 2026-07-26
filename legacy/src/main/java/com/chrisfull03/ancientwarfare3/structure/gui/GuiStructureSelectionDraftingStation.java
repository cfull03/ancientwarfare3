package com.chrisfull03.ancientwarfare3.structure.gui;

import net.minecraft.client.Minecraft;
import com.chrisfull03.ancientwarfare3.structure.template.StructureTemplateManager;

import java.util.Set;

public class GuiStructureSelectionDraftingStation extends GuiStructureSelectionBase {

	private final GuiDraftingStation parent;

	public GuiStructureSelectionDraftingStation(GuiDraftingStation parent) {
		super(parent.getContainer());
		this.parent = parent;
	}

	@Override
	protected Set<String> getTemplatesForDisplay() {
		return StructureTemplateManager.getSurvivalTemplates();
	}

	@Override
	protected boolean onGuiCloseRequested() {
		Minecraft.getMinecraft().displayGuiScreen(parent);
		return false;
	}
}
