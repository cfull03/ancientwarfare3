package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase.ActivationEvent;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.interfaces.IScrollableCallback;
import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public class Scrollbar extends GuiElement {
	private static final int MIN_HANDLE_HEIGHT = 10;
	static final int borderSize = 1;

	int totalAreaSize;
	int viewSize;
	double viewPercent;

	int handleTopMax;
	int handleTop;
	int handleWidth;
	int handleHeight;

	boolean pressed;
	boolean dragging;
	int lastMouseY;
	int topIndex;

	private final IScrollableCallback parent;

	public Scrollbar(int topLeftX, int topLeftY, int width, int height, IScrollableCallback parentCaller) {
		super(topLeftX, topLeftY, width, height);

		viewSize = height - borderSize * 2;
		handleTop = 0;
		handleHeight = viewSize;
		handleWidth = width - borderSize * 2;
		setAreaSize(height);
		parent = parentCaller;

		addNewListener(new Listener(Listener.MOUSE_MOVED) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				if (dragging) {
					int dy = evt.my - lastMouseY;
					handleTop += dy;
					lastMouseY = evt.my;
					updateHandlePosition();
				}
				return true;
			}
		});

		addNewListener(new Listener(Listener.MOUSE_DOWN) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				dragging = false;
				pressed = false;
				lastMouseY = evt.my;
				if (isMouseOverHandle(evt.mx, evt.my)) {
					dragging = true;
				} else if (isMouseOverElement(evt.mx, evt.my)) {
					pressed = true;
				}
				return true;
			}
		});

		addNewListener(new Listener(Listener.MOUSE_UP) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				if (enabled && visible && pressed && isMouseOverElement(evt.mx, evt.my) && !isMouseOverHandle(evt.mx, evt.my)) {
					if (evt.my < renderY + borderSize + handleTop) {
						handleTop -= handleHeight;
					} else {
						handleTop += handleHeight;
					}
					Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
					updateHandlePosition();
				}
				dragging = false;
				pressed = false;
				return true;
			}
		});

		addNewListener(new Listener(Listener.MOUSE_WHEEL) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				if (widget.isMouseOverElement(evt.mx, evt.my)) {
					handleMouseScroll(evt);
				}
				return true;
			}
		});
	}

	public void handleMouseScroll(ActivationEvent evt) {
		handleTop -= evt.mw / 10;
		updateHandlePosition();
	}

	protected boolean isMouseOverHandle(int mouseX, int mouseY) {
		return mouseX >= renderX + borderSize && mouseX < renderX + width - borderSize
				&& mouseY >= renderY + borderSize + handleTop && mouseY < renderY + borderSize + handleTop + handleHeight;
	}

	public void setAreaSize(int size) {
		totalAreaSize = size;
		viewPercent = (double) viewSize / totalAreaSize;
		if (viewPercent > 1.f) {
			viewPercent = 1.f;
		}
		updateHandlePosition();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (visible) {
			RenderTools.renderQuarteredTexture(graphics, widgetTexture1, 256, 256, 80, 120, 40, 128,
					renderX, renderY, width, height);
			RenderTools.renderQuarteredTexture(graphics, widgetTexture1, 256, 256, 120, 120, 32, 128,
					renderX + borderSize, renderY + borderSize + handleTop, handleWidth, handleHeight);
		}
	}

	protected void updateHandlePosition() {
		handleHeight = Math.max(MIN_HANDLE_HEIGHT, (int) (viewSize * viewPercent));
		handleTopMax = viewSize - handleHeight;
		if (handleTop > handleTopMax) {
			handleTop = handleTopMax;
		}
		if (handleTop < 0) {
			handleTop = 0;
		}
		if (parent != null) {
			topIndex = (int) ((totalAreaSize - viewSize) * getPercentScrolled());
			parent.onScrolled(topIndex);
		}
	}

	private float getPercentScrolled() {
		if (handleTopMax == 0) {
			return 0.f;
		}
		return (float) handleTop / handleTopMax;
	}

	public int getTopIndex() {
		return topIndex;
	}
}
