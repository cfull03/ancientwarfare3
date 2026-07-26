package com.chrisfull03.ancientwarfare3.core.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.elements.GuiElement;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Tooltip;
import com.chrisfull03.ancientwarfare3.core.interfaces.IContainerGuiCallback;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITooltipRenderer;
import com.chrisfull03.ancientwarfare3.core.interfaces.IWidgetSelection;
import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public abstract class GuiContainerBase<T extends ContainerBase> extends AbstractContainerScreen<T>
		implements IContainerGuiCallback, ITooltipRenderer, IWidgetSelection {

	private static final LinkedList<Viewport> viewportStack = new LinkedList<>();

	private GuiElement selectedWidget = null;
	protected boolean shouldCloseOnVanillaKeys = true;
	private float partialRenderTick = 0.f;
	private boolean initDone = false;
	private boolean shouldUpdate = false;
	private final List<GuiElement> elements = new ArrayList<>();

	private Tooltip elementTooltip;
	private int elementTooltipX;
	private int elementTooltipY;

	private ItemStack tooltipStack = ItemStack.EMPTY;
	private int tooltipX;
	private int tooltipY;

	private ResourceLocation backgroundTexture;
	protected GuiGraphics currentGraphics;

	protected Player player;

	protected GuiContainerBase(T container, int xSize, int ySize) {
		super(container, container.player.getInventory(), Component.empty());
		container.setGui(this);
		imageWidth = xSize;
		imageHeight = ySize;
		player = container.player;
		backgroundTexture = GuiElement.backgroundTextureLocation;
	}

	public GuiContainerBase(T container) {
		this(container, 256, 240);
	}

	public final void setTexture(String name) {
		backgroundTexture = ResourceLocation.parse(name);
	}

	public final T getContainer() {
		return menu;
	}

	@Override
	public void handleItemStackTooltipRender(ItemStack itemStack, int mouseX, int mouseY) {
		tooltipStack = itemStack;
		tooltipX = mouseX;
		tooltipY = mouseY;
	}

	@Override
	public void handleElementTooltipRender(Tooltip tooltip, int mouseX, int mouseY) {
		elementTooltip = tooltip;
		elementTooltipX = mouseX;
		elementTooltipY = mouseY;
	}

	protected void clearElements() {
		if (selectedWidget != null && elements.contains(selectedWidget)) {
			selectedWidget = null;
		}
		elements.clear();
	}

	protected void addGuiElement(GuiElement element) {
		elements.add(element);
	}

	protected void removeGuiElement(GuiElement element) {
		elements.remove(element);
	}

	private void dispatchMouseEvent(int type, int button, boolean state, int mouseX, int mouseY, int wheel) {
		ActivationEvent evt = new ActivationEvent(type, button, state, mouseX, mouseY, wheel);
		for (GuiElement element : elements) {
			element.handleMouseInput(evt);
		}
	}

	private void dispatchKeyboardEvent(int type, int key, char ch, boolean state) {
		ActivationEvent evt = new ActivationEvent(type, key, ch, state);
		for (GuiElement element : elements) {
			element.handleKeyboardInput(evt);
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		dispatchMouseEvent(Listener.MOUSE_DOWN, button, true, (int) mouseX, (int) mouseY, 0);
		if (selectedWidget == null) {
			return super.mouseClicked(mouseX, mouseY, button);
		}
		return true;
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		dispatchMouseEvent(Listener.MOUSE_UP, button, false, (int) mouseX, (int) mouseY, 0);
		if (selectedWidget == null) {
			return super.mouseReleased(mouseX, mouseY, button);
		}
		return true;
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		dispatchMouseEvent(Listener.MOUSE_MOVED, button, true, (int) mouseX, (int) mouseY, 0);
		if (selectedWidget == null) {
			return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
		}
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		dispatchMouseEvent(Listener.MOUSE_WHEEL, -1, false, (int) mouseX, (int) mouseY, (int) (scrollY * 120));
		if (selectedWidget == null) {
			return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
		}
		return true;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		dispatchKeyboardEvent(Listener.KEY_DOWN, keyCode, '\0', true);
		if (selectedWidget == null) {
			if (keyCode == 256 || keyCode == minecraft.options.keyInventory.getKey().getValue()) {
				if (shouldCloseOnVanillaKeys) {
					closeGui();
					return true;
				}
			}
			return super.keyPressed(keyCode, scanCode, modifiers);
		}
		return true;
	}

	@Override
	public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
		dispatchKeyboardEvent(Listener.KEY_UP, keyCode, '\0', false);
		if (selectedWidget == null) {
			return super.keyReleased(keyCode, scanCode, modifiers);
		}
		return true;
	}

	@Override
	public boolean charTyped(char codePoint, int modifiers) {
		dispatchKeyboardEvent(Listener.KEY_DOWN, 0, codePoint, true);
		if (selectedWidget == null) {
			return super.charTyped(codePoint, modifiers);
		}
		return true;
	}

	protected final void closeGui() {
		if (onGuiCloseRequested()) {
			Minecraft.getInstance().player.closeContainer();
		}
	}

	protected boolean onGuiCloseRequested() {
		return true;
	}

	@Override
	protected void init() {
		super.init();
		if (!initDone) {
			initElements();
			initDone = true;
		}
		setupElements();
		for (GuiElement element : elements) {
			element.updateGuiPosition(leftPos, topPos);
		}
	}

	@Override
	protected void containerTick() {
		if (shouldUpdate) {
			getContainer().setGui(this);
			init();
			shouldUpdate = false;
		}
		super.containerTick();
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		if (backgroundTexture != null) {
			int x = (width - imageWidth) / 2;
			int y = (height - imageHeight) / 2;
			RenderTools.renderQuarteredTexture(graphics, backgroundTexture, 256, 256, 0, 0, 256, 240, x, y, imageWidth, imageHeight);
		}
		for (Slot slot : menu.slots) {
			RenderTools.renderQuarteredTexture(graphics, GuiElement.widgetTexture1, 256, 256, 152, 120, 18, 18,
					leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18);
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		partialRenderTick = partialTick;
		currentGraphics = graphics;
		super.render(graphics, mouseX, mouseY, partialTick);

		long time = System.currentTimeMillis();
		for (GuiElement element : elements) {
			element.render(graphics, mouseX, mouseY, partialRenderTick);
			element.postRender(mouseX, mouseY, partialRenderTick, time, this);
		}

		if (!tooltipStack.isEmpty()) {
			graphics.renderTooltip(font, tooltipStack, tooltipX, tooltipY);
			tooltipStack = ItemStack.EMPTY;
		}
		if (elementTooltip != null) {
			elementTooltip.renderTooltip(graphics, elementTooltipX, elementTooltipY, partialRenderTick);
			elementTooltip = null;
		}
		currentGraphics = null;
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		// Custom elements render in screen space after super.render().
	}

	@Override
	protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
		if (hoveredSlot != null && hoveredSlot.hasItem()) {
			tooltipStack = hoveredSlot.getItem();
			tooltipX = mouseX;
			tooltipY = mouseY;
		} else if (!menu.getCarried().isEmpty()) {
			tooltipStack = menu.getCarried();
			tooltipX = mouseX;
			tooltipY = mouseY;
		}
	}

	@Override
	public void refreshGui() {
		shouldUpdate = true;
	}

	public abstract void initElements();

	public abstract void setupElements();

	@Override
	public void handlePacketData(CompoundTag data) {}

	@Override
	public void onWidgetSelected(GuiElement element) {
		selectedWidget = element;
		element.setSelected(true);
	}

	@Override
	public void onWidgetDeselected(GuiElement element) {
		if (selectedWidget == element) {
			selectedWidget = null;
		}
		element.setSelected(false);
	}

	public void onCompositeCleared(List<GuiElement> compositeElements) {
		if (compositeElements.contains(selectedWidget)) {
			selectedWidget = null;
		}
	}

	public static class ActivationEvent {
		public final int type;
		public int key;
		public int mButton;
		public boolean state;
		public char ch;
		public int mx;
		public int my;
		public int mw;

		public ActivationEvent(int type, int button, boolean state, int mx, int my, int mw) {
			this.type = type;
			mButton = button;
			this.state = state;
			this.mx = mx;
			this.my = my;
			this.mw = mw;
		}

		public ActivationEvent(int type, int key, char character, boolean state) {
			this.type = type;
			this.key = key;
			ch = character;
			this.state = state;
		}
	}

	public static void pushViewport(GuiGraphics graphics, int x, int y, int w, int h) {
		int tlx = x;
		int tly = y;
		int brx = x + w;
		int bry = y + h;

		Viewport parent = viewportStack.peek();
		if (parent != null) {
			if (tlx < parent.x) {
				tlx = parent.x;
			}
			if (brx > parent.x + parent.w) {
				brx = parent.x + parent.w;
			}
			if (tly < parent.y) {
				tly = parent.y;
			}
			if (bry > parent.y + parent.h) {
				bry = parent.y + parent.h;
			}
		}
		x = tlx;
		y = tly;
		w = brx - tlx;
		h = bry - tly;

		viewportStack.push(new Viewport(x, y, w, h));
		graphics.enableScissor(x, y, x + w, y + h);
	}

	public static void popViewport(GuiGraphics graphics) {
		viewportStack.poll();
		Viewport parent = viewportStack.peek();
		if (parent != null) {
			graphics.enableScissor(parent.x, parent.y, parent.x + parent.w, parent.y + parent.h);
		} else {
			graphics.disableScissor();
		}
	}

	private static class Viewport {
		final int x;
		final int y;
		final int w;
		final int h;

		Viewport(int x, int y, int w, int h) {
			this.x = x;
			this.y = y;
			this.w = w;
			this.h = h;
		}
	}
}
