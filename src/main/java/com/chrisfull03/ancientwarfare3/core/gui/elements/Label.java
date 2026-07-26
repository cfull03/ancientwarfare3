package com.chrisfull03.ancientwarfare3.core.gui.elements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

public class Label extends GuiElement {
	private String text;
	private boolean renderCentered = false;
	private int color = 0xffffffff;
	private boolean renderShadow;

	public Label(int topLeftX, int topLeftY, String text) {
		super(topLeftX, topLeftY);
		setText(text);
	}

	public Label setRenderCentered() {
		renderCentered = true;
		return this;
	}

	public Label setColor(int color) {
		this.color = color;
		return this;
	}

	public Label setShadow(boolean renderShadow) {
		this.renderShadow = renderShadow;
		return this;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (visible) {
			drawText(graphics, renderCentered ? width / 2 : 0);
		}
	}

	private void drawText(GuiGraphics graphics, int offset) {
		var font = Minecraft.getInstance().font;
		if (width < font.width(text)) {
			graphics.drawWordWrap(font, Component.literal(text), renderX - offset, renderY, width, 0xDDDDDD);
		} else if (renderShadow) {
			graphics.drawString(font, text, renderX - offset, renderY, color, true);
		} else {
			graphics.drawString(font, text, renderX - offset, renderY, color, false);
		}
	}

	public void setText(String text) {
		if (text == null) {
			text = "";
		}
		this.text = I18n.get(text);
		setTooltipIfFound(text);
		width = Minecraft.getInstance().font.width(this.text);
		height = 8;
	}

	public String getText() {
		return text;
	}
}
