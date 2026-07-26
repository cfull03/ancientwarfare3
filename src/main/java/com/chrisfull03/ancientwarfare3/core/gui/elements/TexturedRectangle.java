package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class TexturedRectangle extends GuiElement {
	ResourceLocation texture;
	private float u1;
	private float v1;
	private float u2;
	private float v2;
	private int texW;
	private int texH;

	public TexturedRectangle(int topLeftX, int topLeftY, int width, int height, ResourceLocation texture,
			int tx, int ty, int u, int v, int uw, int vh) {
		super(topLeftX, topLeftY, width, height);

		float perX = 1.f / tx;
		float perY = 1.f / ty;
		u1 = u * perX;
		v1 = v * perY;
		u2 = (u + uw) * perX;
		v2 = (v + vh) * perY;
		this.texture = texture;
		texW = tx;
		texH = ty;
	}

	public void setTexture(ResourceLocation texture) {
		this.texture = texture;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (visible && texture != null) {
			RenderTools.renderTexturedQuad(graphics, texture, renderX, renderY, renderX + width, renderY + height,
					u1, v1, u2, v2, texW, texH);
		}
	}
}
