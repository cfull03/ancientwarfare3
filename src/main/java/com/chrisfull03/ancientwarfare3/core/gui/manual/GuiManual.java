package com.chrisfull03.ancientwarfare3.core.gui.manual;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.container.ContainerManual;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.TextureData;
import com.chrisfull03.ancientwarfare3.core.gui.elements.ImageButton;
import com.chrisfull03.ancientwarfare3.core.gui.manual.elements.BaseElementWrapper;
import com.chrisfull03.ancientwarfare3.core.manual.IContentElement;
import com.chrisfull03.ancientwarfare3.core.manual.ManualContentRegistry;
import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.awt.Color;
import java.util.Collections;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class GuiManual extends GuiContainerBase<ContainerManual> {

	private static final int BOOK_WIDTH = 412;
	private static final int PAGE_WIDTH = BOOK_WIDTH / 2;
	private static final int BOOK_HEIGHT = 254;
	public static final int FOOTER_HEIGHT = 14;
	private static final ResourceLocation MANUAL_TEXTURE =
			ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, "textures/gui/manual.png");
	private static final int HORIZONTAL_PAGE_PADDING = 8;
	private static final int VERTICAL_PAGE_PADDING = 7;
	private static final String INITIAL_CATEGORY = "table_of_contents";

	@SuppressWarnings("rawtypes")
	private List<List<BaseElementWrapper>> pageElements = Collections.emptyList();
	private int currentPageIndex = 0;
	private Page leftPage;
	private Page rightPage;
	private ImageButton backButton;
	private String currentCategory = INITIAL_CATEGORY;
	private String previousCategory = "";

	public GuiManual(ContainerManual container, Inventory inv, Component title) {
		super(container, BOOK_WIDTH, BOOK_HEIGHT);
		loadCategory(currentCategory);
	}

	@SuppressWarnings("rawtypes")
	private void loadCategory(String category) {
		List<IContentElement> elements = ManualContentRegistry.getCategoryContent(category);
		int innerPageWidth = BOOK_WIDTH / 2 - HORIZONTAL_PAGE_PADDING - 2 * Page.getPadding();
		pageElements = ElementWrapperFactory.getPagedWrappedContent(this, elements, innerPageWidth, getInnerPageHeight());
	}

	private int getInnerPageHeight() {
		return BOOK_HEIGHT - 2 * VERTICAL_PAGE_PADDING - 2 * Page.getPadding() - FOOTER_HEIGHT;
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		int x = (width - imageWidth) / 2;
		int y = (height - imageHeight) / 2;
		RenderTools.renderQuarteredTexture(graphics, MANUAL_TEXTURE, 512, 512, 0, 0, BOOK_WIDTH, BOOK_HEIGHT,
				x, y, imageWidth, imageHeight);
	}

	@Override
	public void initElements() {
		int pageWidth = PAGE_WIDTH - HORIZONTAL_PAGE_PADDING;
		int pageHeight = BOOK_HEIGHT - 2 * VERTICAL_PAGE_PADDING;
		leftPage = new Page(this, HORIZONTAL_PAGE_PADDING, VERTICAL_PAGE_PADDING, pageWidth, pageHeight,
				new TextureData(MANUAL_TEXTURE, 512, 512, HORIZONTAL_PAGE_PADDING, BOOK_HEIGHT + VERTICAL_PAGE_PADDING,
						pageWidth, pageHeight), true);
		addGuiElement(leftPage);

		rightPage = new Page(this, PAGE_WIDTH, VERTICAL_PAGE_PADDING, PAGE_WIDTH - HORIZONTAL_PAGE_PADDING,
				BOOK_HEIGHT - 2 * VERTICAL_PAGE_PADDING,
				new TextureData(MANUAL_TEXTURE, 512, 512, PAGE_WIDTH, BOOK_HEIGHT + VERTICAL_PAGE_PADDING,
						pageWidth, pageHeight), false);
		addGuiElement(rightPage);

		backButton = new ImageButton(-8, 0, 14, 16,
				new TextureData(MANUAL_TEXTURE, 512, 512, 412, 41, 14, 16), Color.GRAY, Color.CYAN) {
			@Override
			protected void onPressed(int mButton) {
				setCurrentCategory(previousCategory);
			}
		};
		addGuiElement(backButton);
	}

	@SuppressWarnings("rawtypes")
	private List<BaseElementWrapper> getPageElements(int pageNumber) {
		return pageElements.size() > pageNumber ? pageElements.get(pageNumber) : Collections.emptyList();
	}

	@Override
	public void setupElements() {
		leftPage.updateContentElements(getPageElements(getCurrentPageIndex()));
		rightPage.updateContentElements(getPageElements(getCurrentPageIndex() + 1));
		backButton.setVisible(!currentCategory.equals(INITIAL_CATEGORY));
	}

	public int getCurrentPageIndex() {
		return currentPageIndex;
	}

	public void setCurrentPageIndex(int currentPageIndex) {
		this.currentPageIndex = currentPageIndex;
		refreshGui();
	}

	public int getPageCount() {
		return pageElements.size();
	}

	public void setCurrentCategory(String category) {
		if (category == null || category.isEmpty()) {
			category = INITIAL_CATEGORY;
		}
		currentPageIndex = 0;
		previousCategory = currentCategory;
		currentCategory = category;
		loadCategory(category);
		refreshGui();
	}
}
