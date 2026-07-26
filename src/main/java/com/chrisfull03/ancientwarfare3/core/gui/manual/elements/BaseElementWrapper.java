package com.chrisfull03.ancientwarfare3.core.gui.manual.elements;

import com.chrisfull03.ancientwarfare3.core.gui.elements.GuiElement;
import com.chrisfull03.ancientwarfare3.core.gui.manual.GuiManual;
import com.chrisfull03.ancientwarfare3.core.manual.IContentElement;
import net.minecraft.client.gui.GuiGraphics;

public abstract class BaseElementWrapper<T extends IContentElement> extends GuiElement {
	private final GuiManual gui;
	private final T element;

	public BaseElementWrapper(GuiManual gui, int topLeftX, int topLeftY, int width, int height, T element) {
		super(topLeftX, topLeftY, width, height);
		this.gui = gui;
		this.element = element;
	}

	protected T getElement() {
		return element;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
	}

	public int getTopLeftY() {
		return topLeftY;
	}

	public int getHeight() {
		return height;
	}

	public boolean shouldKeepWithNext() {
		return false;
	}

	protected GuiManual getGui() {
		return gui;
	}
}
