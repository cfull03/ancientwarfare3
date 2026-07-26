package com.chrisfull03.ancientwarfare3.core.gui.manual.elements;

import com.chrisfull03.ancientwarfare3.core.gui.manual.GuiManual;
import com.chrisfull03.ancientwarfare3.core.gui.manual.IElementWrapperCreator;
import com.chrisfull03.ancientwarfare3.core.manual.ImageElement;
import com.chrisfull03.ancientwarfare3.core.util.TextureUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class ImageElementWrapper extends BaseElementWrapper<ImageElement> {
	private static final int BOTTOM_PADDING = 4;
	private final ResourceLocation texture;

	public ImageElementWrapper(GuiManual gui, int topLeftY, int width, int height, ImageElement element) {
		super(gui, 0, topLeftY, width, height, element);
		texture = TextureUtils.getTextureLocation("registry/manual/" + getElement().getPath().replaceFirst("^/", ""));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		int textureWidth = getElement().getWidth();
		int textureHeight = getElement().getHeight();
		float scale = getScale(width, textureWidth);
		int scaledWidth = (int) (scale * textureWidth);
		int scaledHeight = (int) (textureHeight * scale);
		int padding = Math.max(0, (width - scaledWidth) / 2);
		graphics.blit(texture, renderX + padding, renderY, scaledWidth, scaledHeight, 0, 0,
				textureWidth, textureHeight, textureWidth, textureHeight);
	}

	private static float getScale(int width, int textureWidth) {
		return width < textureWidth ? (float) width / textureWidth : 1.0f;
	}

	public static class Creator implements IElementWrapperCreator<ImageElement> {
		@Override
		public List<BaseElementWrapper<ImageElement>> construct(GuiManual gui, int topLeftY, int width,
				int remainingPageHeight, int emptyPageHeight, ImageElement element) {
			int scaledHeight = (int) (getScale(width, element.getWidth()) * element.getHeight());
			return List.of(new ImageElementWrapper(gui, remainingPageHeight < scaledHeight ? 0 : topLeftY, width,
					scaledHeight + BOTTOM_PADDING, element));
		}
	}
}
