package com.chrisfull03.ancientwarfare3.core.gui.manual;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.TextureData;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Composite;
import com.chrisfull03.ancientwarfare3.core.gui.elements.GuiElement;
import com.chrisfull03.ancientwarfare3.core.gui.manual.elements.BaseElementWrapper;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

import static com.chrisfull03.ancientwarfare3.core.gui.manual.GuiManual.FOOTER_HEIGHT;

public class Page extends Composite {
	private static final int PADDING = 7;
	private final boolean leftPage;
	private final TextureData textureData;

	public Page(GuiContainerBase gui, int topLeftX, int topLeftY, int width, int height, TextureData textureData,
			boolean leftPage) {
		super(gui, topLeftX, topLeftY, width, height);
		this.textureData = textureData;
		this.leftPage = leftPage;
	}

	public static int getPadding() {
		return PADDING;
	}

	@SuppressWarnings("rawtypes")
	public void updateContentElements(List<BaseElementWrapper> contentElements) {
		clearElements();
		contentElements.forEach(this::addGuiElement);
		addPaging();
	}

	@Override
	public GuiManual getGui() {
		return (GuiManual) super.getGui();
	}

	@Override
	public void updateGuiPosition(int guiLeft, int guiTop) {
		super.updateGuiPosition(guiLeft + PADDING, guiTop + PADDING);
	}

	private void addPaging() {
		addGuiElement(new Paging(getGui(), 0, height - 2 * PADDING - FOOTER_HEIGHT, width - 2 * PADDING, FOOTER_HEIGHT,
				textureData.getTexture(), leftPage));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		for (GuiElement element : this.elements) {
			element.render(graphics, mouseX, mouseY, partialTick);
		}
	}
}
