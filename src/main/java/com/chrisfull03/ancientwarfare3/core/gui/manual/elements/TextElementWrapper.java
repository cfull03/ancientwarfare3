package com.chrisfull03.ancientwarfare3.core.gui.manual.elements;

import com.chrisfull03.ancientwarfare3.core.gui.manual.GuiManual;
import com.chrisfull03.ancientwarfare3.core.gui.manual.IElementWrapperCreator;
import com.chrisfull03.ancientwarfare3.core.manual.TextElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@OnlyIn(Dist.CLIENT)
public class TextElementWrapper extends BaseElementWrapper<TextElement> {
	private static final int SPACING = 9;

	public TextElementWrapper(GuiManual gui, int topLeftY, int width, int height, TextElement element) {
		super(gui, 0, topLeftY, width, height, element);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawWordWrap(Minecraft.getInstance().font, Component.literal(getElement().getText()),
				renderX, renderY, width, 0x000000);
	}

	@Override
	public int getHeight() {
		return super.getHeight() + SPACING;
	}

	public static class Creator implements IElementWrapperCreator<TextElement> {
		@Override
		public List<BaseElementWrapper<TextElement>> construct(GuiManual gui, int topLeftY, int width,
				int remainingPageHeight, int emptyPageHeight, TextElement element) {
			Font font = Minecraft.getInstance().font;
			List<String> textLines = wrapLines(font, element.getText(), width);
			int fontHeight = font.lineHeight;
			int textHeight = fontHeight * textLines.size();

			if (textHeight <= remainingPageHeight) {
				return List.of(new TextElementWrapper(gui, topLeftY, width, textHeight, element));
			}

			List<BaseElementWrapper<TextElement>> result = new ArrayList<>();
			int linesCurrent = Math.max(remainingPageHeight / fontHeight, 0);
			if (remainingPageHeight >= 2 * fontHeight) {
				TextElement firstElement = new TextElement(textLines.stream().limit(linesCurrent).collect(Collectors.joining("\n")));
				result.add(new TextElementWrapper(gui, topLeftY, width, linesCurrent * fontHeight, firstElement));
			}
			result.addAll(getNextElements(gui, width, emptyPageHeight, textLines, fontHeight, linesCurrent));
			return result;
		}

		private List<BaseElementWrapper<TextElement>> getNextElements(GuiManual gui, int width, int emptyPageHeight,
				List<String> textLines, int fontHeight, int linesCurrent) {
			int skipLines = linesCurrent;
			List<BaseElementWrapper<TextElement>> nextElements = new ArrayList<>();
			int maxLinesOnPage = emptyPageHeight / fontHeight;
			while (textLines.size() - skipLines > 0) {
				int linesToAdd = Math.min(textLines.size() - skipLines, maxLinesOnPage);
				TextElement textElement = new TextElement(textLines.stream().skip(skipLines).limit(linesToAdd)
						.collect(Collectors.joining("\n")));
				nextElements.add(new TextElementWrapper(gui, 0, width, linesToAdd * fontHeight, textElement));
				skipLines += linesToAdd;
			}
			return nextElements;
		}

		private static List<String> wrapLines(Font font, String text, int width) {
			List<String> lines = new ArrayList<>();
			font.getSplitter().splitLines(text, width, Style.EMPTY, false,
					(style, start, end) -> lines.add(text.substring(start, end)));
			return lines;
		}
	}
}
