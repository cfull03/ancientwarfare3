package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.gui.GuiGraphics;

public class ProgressBar extends GuiElement {
	private float progress;
	private boolean red;

	public ProgressBar(int topLeftX, int topLeftY, int width, int height) {
		super(topLeftX, topLeftY, width, height);
	}

	public void setRed(boolean red) {
		this.red = red;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (visible) {
			RenderTools.renderQuarteredTexture(graphics, widgetTexture2, 256, 256, 0, 0, 256, 40,
					renderX, renderY, width, height);

			int fillWidth = this.width - 6;
			int y = 234;
			if (red) {
				y += 10;
			}
			fillWidth = (int) (fillWidth * progress);
			RenderTools.renderQuarteredTexture(graphics, widgetTexture1, 256, 256, 152, y, 104, 10,
					renderX + 3, renderY + 3, fillWidth, height - 6);
		}
	}

	public void setProgress(float percent) {
		progress = percent;
	}
}
