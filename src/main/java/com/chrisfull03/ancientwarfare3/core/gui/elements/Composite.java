package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase.ActivationEvent;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public class Composite extends GuiElement {
	protected List<GuiElement> elements = new ArrayList<>();
	private final GuiContainerBase gui;

	public GuiContainerBase getGui() {
		return gui;
	}

	public Composite(GuiContainerBase gui, int topLeftX, int topLeftY, int width, int height) {
		super(topLeftX, topLeftY, width, height);
		this.gui = gui;
		addDefaultListeners();
		keyboardInterface = true;
		mouseInterface = true;
	}

	protected void addDefaultListeners() {
		addNewListener(new Listener(Listener.ALL_EVENTS) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				if ((evt.type & Listener.KEY_TYPES) != 0) {
					for (GuiElement element : elements) {
						element.handleKeyboardInput(evt);
					}
				} else if ((evt.type & Listener.MOUSE_TYPES) != 0) {
					if (isMouseOverElement(evt.mx, evt.my)) {
						int x = evt.mx;
						int y = evt.my;
						for (GuiElement element : elements) {
							element.handleMouseInput(evt);
						}
						evt.mx = x;
						evt.my = y;
					} else if (evt.type == Listener.MOUSE_UP) {
						for (GuiElement element : elements) {
							element.setSelected(false);
						}
					}
				}
				return true;
			}
		});
	}

	public void clearElements() {
		gui.onCompositeCleared(elements);
		elements.clear();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (!isMouseOverElement(mouseX, mouseY)) {
			mouseX = Integer.MIN_VALUE;
			mouseY = Integer.MIN_VALUE;
		}
		setViewport(graphics);
		if (drawBackground()) {
			RenderTools.renderQuarteredTexture(graphics, backgroundTextureLocation, 256, 256, 0, 0, 256, 240,
					renderX, renderY, width, height);
		}
		for (GuiElement element : elements) {
			element.render(graphics, mouseX, mouseY, partialTick);
		}
		popViewport(graphics);
	}

	protected boolean drawBackground() {
		return true;
	}

	public void addGuiElement(GuiElement element) {
		if (!elements.contains(element)) {
			elements.add(element);
		}
	}

	protected void setViewport(GuiGraphics graphics) {
		int x = renderX + getPaddingX();
		int y = renderY + getPaddingY();
		int w = width - 2 * getPaddingX();
		int h = height - 2 * getPaddingY();
		GuiContainerBase.pushViewport(graphics, x, y, w, h);
	}

	protected int getPaddingY() {
		return 3;
	}

	protected int getPaddingX() {
		return 3;
	}

	protected void popViewport(GuiGraphics graphics) {
		GuiContainerBase.popViewport(graphics);
	}

	@Override
	public void updateGuiPosition(int guiLeft, int guiTop) {
		super.updateGuiPosition(guiLeft, guiTop);
		updateElementPositions();
	}

	protected void updateElementPositions() {
		for (GuiElement element : elements) {
			element.updateGuiPosition(renderX, renderY);
		}
	}

	public boolean isMouseOverSubElement(int mx, int my) {
		for (GuiElement el : elements) {
			if (el.isMouseOverElement(mx, my)) {
				return true;
			}
		}
		return false;
	}

	public void setSize(int width, int height) {
		this.width = width;
		this.height = height;
	}
}
