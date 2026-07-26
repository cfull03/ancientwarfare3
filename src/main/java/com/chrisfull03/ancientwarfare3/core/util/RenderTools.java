package com.chrisfull03.ancientwarfare3.core.util;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class RenderTools {
	private RenderTools() {}

	public static void renderQuarteredTexture(GuiGraphics g, ResourceLocation tex, int textureWidth, int textureHeight,
			int texStartX, int texStartY, int texUsedWidth, int texUsedHeight,
			int renderStartX, int renderStartY, int renderWidth, int renderHeight) {
		int halfTexW = texUsedWidth / 2;
		int halfTexH = texUsedHeight / 2;
		int halfRenderW = renderWidth / 2;
		int halfRenderH = renderHeight / 2;

		g.blit(tex, renderStartX, renderStartY, halfRenderW, halfRenderH,
				texStartX, texStartY, halfTexW, halfTexH, textureWidth, textureHeight);
		g.blit(tex, renderStartX + halfRenderW, renderStartY, renderWidth - halfRenderW, halfRenderH,
				texStartX + halfTexW, texStartY, texUsedWidth - halfTexW, halfTexH, textureWidth, textureHeight);
		g.blit(tex, renderStartX, renderStartY + halfRenderH, halfRenderW, renderHeight - halfRenderH,
				texStartX, texStartY + halfTexH, halfTexW, texUsedHeight - halfTexH, textureWidth, textureHeight);
		g.blit(tex, renderStartX + halfRenderW, renderStartY + halfRenderH, renderWidth - halfRenderW, renderHeight - halfRenderH,
				texStartX + halfTexW, texStartY + halfTexH, texUsedWidth - halfTexW, texUsedHeight - halfTexH, textureWidth, textureHeight);
	}

	public static void renderTexturedQuad(GuiGraphics g, ResourceLocation tex, int x1, int y1, int x2, int y2,
			float u1, float v1, float u2, float v2, int texW, int texH) {
		int uOffset = (int) (u1 * texW);
		int vOffset = (int) (v1 * texH);
		int uWidth = (int) ((u2 - u1) * texW);
		int vHeight = (int) ((v2 - v1) * texH);
		g.blit(tex, x1, y1, x2 - x1, y2 - y1, uOffset, vOffset, uWidth, vHeight, texW, texH);
	}
}
