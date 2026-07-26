package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase.ActivationEvent;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITooltipRenderer;
import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public class ItemSlot extends GuiElement {
	private ItemStack item = ItemStack.EMPTY;
	protected ITooltipRenderer render;
	protected boolean highlightOnMouseOver = true;
	protected boolean renderItemQuantity = true;
	protected boolean renderSlotBackground = true;
	protected boolean renderLabel = false;

	public ItemSlot(int topLeftX, int topLeftY, ItemStack item, ITooltipRenderer render) {
		super(topLeftX - 1, topLeftY - 1, 18, 18);
		this.item = item;
		this.render = render;

		addNewListener(new Listener(Listener.MOUSE_DOWN) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				if (widget.isMouseOverElement(evt.mx, evt.my)) {
					ItemStack stack = Minecraft.getInstance().player.containerMenu.getCarried();
					onSlotClicked(stack, evt.mButton == 1);
				}
				return true;
			}
		});
	}

	public void setRenderLabel(boolean val) {
		renderLabel = val;
	}

	public void setItem(ItemStack item) {
		this.item = item;
	}

	public ItemSlot setRenderTooltip(boolean val) {
		renderTooltip = val;
		return this;
	}

	public ItemSlot setRenderItemQuantity(boolean val) {
		renderItemQuantity = val;
		return this;
	}

	public ItemSlot setHighlightOnMouseOver(boolean val) {
		highlightOnMouseOver = val;
		return this;
	}

	public ItemSlot setRenderSlotBackground(boolean val) {
		renderSlotBackground = val;
		return this;
	}

	public ItemStack getStack() {
		return item;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (visible) {
			Minecraft mc = Minecraft.getInstance();
			if (renderSlotBackground) {
				RenderTools.renderQuarteredTexture(graphics, widgetTexture1, 256, 256, 152, 120, 18, 18,
						renderX, renderY, width, height);
			}

			if (!item.isEmpty()) {
				int itemX = renderX + 1;
				int itemY = renderY + 1;
				graphics.renderItem(item, itemX, itemY);
				if (renderItemQuantity) {
					graphics.renderItemDecorations(mc.font, item, itemX, itemY);
				}
				if (renderLabel) {
					graphics.drawString(mc.font, item.getHoverName(), renderX + 18, renderY + 3, 0xffffffff, true);
				}
			}

			if (isMouseOverElement(mouseX, mouseY)) {
				if (highlightOnMouseOver) {
					graphics.fill(renderX + 1, renderY + 1, renderX + width - 1, renderY + height - 1, 0x80FFFFFF);
				}
				if (renderTooltip && this.render != null) {
					if (tooltip != null) {
						this.render.handleElementTooltipRender(tooltip, mouseX, mouseY);
					} else if (!item.isEmpty()) {
						this.render.handleItemStackTooltipRender(item, mouseX, mouseY);
					}
				}
			}
		}
	}

	public void onSlotClicked(ItemStack stack, boolean rightClicked) {}
}
