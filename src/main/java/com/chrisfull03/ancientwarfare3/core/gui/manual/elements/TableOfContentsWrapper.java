package com.chrisfull03.ancientwarfare3.core.gui.manual.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.gui.elements.GuiElement;
import com.chrisfull03.ancientwarfare3.core.gui.elements.TextButton;
import com.chrisfull03.ancientwarfare3.core.gui.manual.GuiManual;
import com.chrisfull03.ancientwarfare3.core.gui.manual.IElementWrapperCreator;
import com.chrisfull03.ancientwarfare3.core.manual.TableOfContentsElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@OnlyIn(Dist.CLIENT)
public class TableOfContentsWrapper extends BaseElementWrapper<TableOfContentsElement> {
	private static final int SPACING = 5;
	private final List<GuiElement> guiElements = new ArrayList<>();

	public TableOfContentsWrapper(GuiManual gui, int topLeftY, int width, int height, TableOfContentsElement element) {
		super(gui, 0, topLeftY, width, height, element);

		int currentY = topLeftY;
		Font font = Minecraft.getInstance().font;
		int fontHeight = font.lineHeight;
		int itemHeight = fontHeight + SPACING;
		for (TableOfContentsElement.TableOfContentsItem item : element.getItems()) {
			addGuiElement(new TextButton(0, currentY, font.width(item.getText()), fontHeight, item.getText(),
					Color.BLACK, Color.CYAN) {
				@Override
				protected void onPressed(int mButton) {
					getGui().setCurrentCategory(item.getCategory());
				}
			});
			currentY += itemHeight;
		}

		addNewListener(new Listener(Listener.MOUSE_TYPES) {
			@Override
			public boolean onEvent(GuiElement widget, GuiContainerBase.ActivationEvent evt) {
				if ((evt.type & Listener.MOUSE_TYPES) != 0) {
					if (isMouseOverElement(evt.mx, evt.my)) {
						int x = evt.mx;
						int y = evt.my;
						for (GuiElement child : guiElements) {
							child.handleMouseInput(evt);
						}
						evt.mx = x;
						evt.my = y;
					} else if (evt.type == Listener.MOUSE_UP) {
						for (GuiElement child : guiElements) {
							child.setSelected(false);
						}
					}
				}
				return true;
			}
		});
	}

	private void addGuiElement(GuiElement guiElement) {
		guiElements.add(guiElement);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		for (GuiElement element : guiElements) {
			element.render(graphics, mouseX, mouseY, partialTick);
		}
	}

	@Override
	public void updateGuiPosition(int guiLeft, int guiTop) {
		super.updateGuiPosition(guiLeft, guiTop);
		guiElements.forEach(e -> e.updateGuiPosition(guiLeft, guiTop));
	}

	public static class Creator implements IElementWrapperCreator<TableOfContentsElement> {
		@Override
		public List<BaseElementWrapper<TableOfContentsElement>> construct(GuiManual gui, int topLeftY, int width,
				int remainingPageHeight, int emptyPageHeight, TableOfContentsElement element) {
			Font font = Minecraft.getInstance().font;
			int remainingCount = element.getItems().size();
			int remainingHeight = remainingCount * (font.lineHeight + SPACING);

			if (remainingHeight <= remainingPageHeight) {
				return List.of(new TableOfContentsWrapper(gui, topLeftY, width, remainingHeight, element));
			}

			int pageHeight = remainingPageHeight;
			List<BaseElementWrapper<TableOfContentsElement>> ret = new ArrayList<>();
			int yCoord = topLeftY;
			while (remainingCount > 0) {
				int renderCount = Math.min(remainingCount, pageHeight / (font.lineHeight + SPACING));
				if (renderCount <= 0) {
					pageHeight = emptyPageHeight;
					yCoord = 0;
					continue;
				}

				TableOfContentsElement toc = new TableOfContentsElement(element.getItems().stream()
						.skip(element.getItems().size() - remainingCount)
						.limit(renderCount)
						.collect(Collectors.toList()));
				ret.add(new TableOfContentsWrapper(gui, yCoord, width, renderCount * (font.lineHeight + SPACING), toc));

				remainingCount -= renderCount;
				pageHeight = emptyPageHeight;
				yCoord = 0;
			}
			return ret;
		}
	}
}
