package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase.ActivationEvent;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.interfaces.IScrollableCallback;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITooltipRenderer;
import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.gui.GuiGraphics;

public class CompositeScrolled extends Composite implements IScrollableCallback {
	protected Scrollbar scrollbar;
	private int currentTop = 0;

	public CompositeScrolled(GuiContainerBase gui, int topLeftX, int topLeftY, int width, int height) {
		super(gui, topLeftX, topLeftY, width, height);
		scrollbar = new Scrollbar(width - 12, 0, 12, height, this);
	}

	@Override
	public void onScrolled(int newTop) {
		currentTop = newTop;
		updateElementPositions();
	}

	@Override
	protected void updateElementPositions() {
		scrollbar.updateGuiPosition(renderX, renderY);
		for (GuiElement element : elements) {
			element.updateGuiPosition(renderX, renderY - currentTop);
		}
	}

	public void setAreaSize(int height) {
		scrollbar.setAreaSize(height);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (!isMouseOverElement(mouseX, mouseY)) {
			mouseX = Integer.MIN_VALUE;
			mouseY = Integer.MIN_VALUE;
		}
		RenderTools.renderQuarteredTexture(graphics, backgroundTextureLocation, 256, 256, 0, 0, 256, 240,
				renderX, renderY, width, height);
		setViewport(graphics);
		for (GuiElement element : elements) {
			if (element.renderY > renderY + height || element.renderY + element.height < renderY) {
				continue;
			}
			if (element.renderX > renderX + width || element.renderX + element.width < renderX) {
				continue;
			}
			element.render(graphics, mouseX, mouseY, partialTick);
		}
		popViewport(graphics);
		scrollbar.render(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public void postRender(int mouseX, int mouseY, float partialTick, long tick, ITooltipRenderer rend) {
		for (GuiElement element : elements) {
			element.postRender(mouseX, mouseY, partialTick, tick, rend);
		}
	}

	@Override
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
						boolean overElement = false;
						scrollbar.handleMouseInput(evt);
						for (GuiElement element : elements) {
							if (element.isMouseOverElement(evt.mx, evt.my)) {
								overElement = evt.mw == 0 || element.scrollInput;
							}
							element.handleMouseInput(evt);
						}
						if (!overElement && !scrollbar.isMouseOverElement(evt.mx, evt.my) && evt.mw != 0) {
							scrollbar.handleMouseScroll(evt);
						}
					} else {
						if (evt.type == Listener.MOUSE_UP) {
							for (GuiElement element : elements) {
								element.handleMouseInput(evt);
								element.setSelected(false);
							}
						}
						scrollbar.dragging = false;
						scrollbar.pressed = false;
					}
				}
				return true;
			}
		});
	}

	@Override
	public void setSize(int width, int height) {
		this.width = width;
		this.height = height;
		int h = scrollbar.totalAreaSize;
		scrollbar = new Scrollbar(width - 12, 0, 12, height, this);
		scrollbar.setAreaSize(h);
	}
}
