package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public class Tooltip {
	private final List<GuiElement> children = new ArrayList<>();
	int width;
	int height;

	public Tooltip(int width, int height) {
		this.width = width;
		this.height = height;
	}

	public void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
		int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
		if (mouseX + width > screenWidth) {
			mouseX -= 28 + width;
		}
		if (mouseY + height + 6 > screenHeight) {
			mouseY = screenHeight - height - 6;
		}

		mouseX += 12;

		GuiContainerBase.pushViewport(graphics, mouseX - 4, mouseY - 4, width + 8, height + 8);

		for (GuiElement element : children) {
			element.updateGuiPosition(mouseX, mouseY);
		}

		drawBackground(graphics, mouseX, mouseY);

		for (GuiElement element : children) {
			element.render(graphics, -1000, -1000, partialTick);
		}
		GuiContainerBase.popViewport(graphics);
	}

	public final void addTooltipElement(GuiElement element) {
		if (width < element.width) {
			width = element.width + 2;
		}
		if (height < element.height) {
			height = element.height + 2;
		}
		children.add(element);
	}

	private void drawBackground(GuiGraphics graphics, int mouseX, int mouseY) {
		int color1 = -267386864;
		graphics.fillGradient(mouseX - 3, mouseY - 4, mouseX + width + 3, mouseY - 3, color1, color1);
		graphics.fillGradient(mouseX - 3, mouseY + height + 3, mouseX + width + 3, mouseY + height + 4, color1, color1);
		graphics.fillGradient(mouseX - 3, mouseY - 3, mouseX + width + 3, mouseY + height + 3, color1, color1);
		graphics.fillGradient(mouseX - 4, mouseY - 3, mouseX - 3, mouseY + height + 3, color1, color1);
		graphics.fillGradient(mouseX + width + 3, mouseY - 3, mouseX + width + 4, mouseY + height + 3, color1, color1);
		int color2 = 1347420415;
		int color3 = (color2 & 16711422) >> 1 | color2 & -16777216;
		graphics.fillGradient(mouseX - 3, mouseY - 3 + 1, mouseX - 3 + 1, mouseY + height + 3 - 1, color2, color3);
		graphics.fillGradient(mouseX + width + 2, mouseY - 3 + 1, mouseX + width + 3, mouseY + height + 3 - 1, color2, color3);
		graphics.fillGradient(mouseX - 3, mouseY - 3, mouseX + width + 3, mouseY - 3 + 1, color2, color2);
		graphics.fillGradient(mouseX - 3, mouseY + height + 2, mouseX + width + 3, mouseY + height + 3, color3, color3);
	}
}
