package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase.ActivationEvent;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITooltipRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class GuiElement {
	private final List<Listener> actionListeners = new ArrayList<>();

	protected boolean mouseInterface;
	protected boolean keyboardInterface;

	protected boolean enabled;
	protected boolean visible;
	protected boolean selected;
	protected boolean scrollInput = false;
	protected boolean renderTooltip = true;
	protected Tooltip tooltip;

	protected long hoverStart;
	protected int topLeftX;
	protected int topLeftY;
	protected int renderX;
	protected int renderY;
	protected int width;
	protected int height;

	public static final ResourceLocation backgroundTextureLocation =
			ResourceLocation.fromNamespaceAndPath("ancientwarfare", "textures/gui/guibackgroundlarge.png");
	public static final ResourceLocation widgetTexture1 =
			ResourceLocation.fromNamespaceAndPath("ancientwarfare", "textures/gui/guibuttons1.png");
	public static final ResourceLocation widgetTexture2 =
			ResourceLocation.fromNamespaceAndPath("ancientwarfare", "textures/gui/guibuttons2.png");

	public GuiElement(int topLeftX, int topLeftY) {
		this.topLeftX = topLeftX;
		this.topLeftY = topLeftY;
		this.enabled = true;
		this.visible = true;
	}

	public GuiElement(int topLeftX, int topLeftY, int width, int height) {
		this(topLeftX, topLeftY);
		this.width = width;
		this.height = height;
	}

	public void setVisible(boolean visible) {
		this.visible = visible;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public void setScrollable(boolean handleScroll) {
		this.scrollInput = handleScroll;
	}

	public void updateGuiPosition(int guiLeft, int guiTop) {
		renderX = topLeftX + guiLeft;
		renderY = topLeftY + guiTop;
	}

	public void setRenderPosition(int topLeftX, int topLeftY) {
		this.topLeftX = topLeftX;
		this.topLeftY = topLeftY;
	}

	public final void handleMouseInput(ActivationEvent evt) {
		if (mouseInterface && visible && enabled && !actionListeners.isEmpty()) {
			for (Listener listener : actionListeners) {
				if ((listener.type & evt.type) != 0) {
					if (!listener.onEvent(this, evt)) {
						break;
					}
				}
			}
		}
	}

	public final void handleKeyboardInput(ActivationEvent evt) {
		if (keyboardInterface && visible && enabled && !actionListeners.isEmpty()) {
			for (Listener listener : actionListeners) {
				if ((listener.type & evt.type) != 0) {
					if (!listener.onEvent(this, evt)) {
						break;
					}
				}
			}
		}
	}

	public final void addNewListener(Listener listener) {
		actionListeners.add(listener);
		if ((listener.type & Listener.MOUSE_TYPES) != 0) {
			mouseInterface = true;
		}
		if ((listener.type & Listener.KEY_TYPES) != 0) {
			keyboardInterface = true;
		}
	}

	public final boolean isMouseOverElement(int mouseX, int mouseY) {
		return mouseX >= renderX && mouseX < renderX + width && mouseY >= renderY && mouseY < renderY + height;
	}

	public abstract void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);

	public void postRender(int mouseX, int mouseY, float partialTick, long tick, ITooltipRenderer rend) {
		if (tooltip == null) {
			return;
		}
		if (isMouseOverElement(mouseX, mouseY)) {
			if (hoverStart == -1) {
				hoverStart = tick;
			} else if (tick - hoverStart > 500) {
				rend.handleElementTooltipRender(tooltip, mouseX, mouseY);
			}
		} else {
			hoverStart = -1;
		}
	}

	public void setTooltip(Tooltip tip) {
		tooltip = tip;
	}

	public void addTooltip(String text) {
		addTooltip(text, 40);
	}

	public void addTooltip(String text, int maxWidthInChars) {
		List<String> textLines = Arrays.asList(I18n.get(text).split("\\\\n"));
		List<String> textLinesWrapped = new ArrayList<>();
		for (String textLine : textLines) {
			if (textLine.length() > maxWidthInChars) {
				textLinesWrapped.addAll(wrapText(textLine, maxWidthInChars));
			} else {
				textLinesWrapped.add(textLine);
			}
		}

		var font = Minecraft.getInstance().font;
		int tooltipWidth = font.width(textLinesWrapped.getFirst());
		int tooltipHeight = 0;

		for (int i = 0; i < textLinesWrapped.size(); i++) {
			int lineWidth = font.width(textLinesWrapped.get(i));
			if (lineWidth > tooltipWidth) {
				tooltipWidth = lineWidth;
			}
			tooltipHeight = addLineSpacing(tooltipHeight, i, textLinesWrapped.size());
		}

		if (tooltip == null) {
			tooltip = new Tooltip(tooltipWidth, tooltipHeight);
		}

		tooltipHeight = 0;
		for (int i = 0; i < textLinesWrapped.size(); i++) {
			tooltip.addTooltipElement(new Label(0, tooltipHeight, textLinesWrapped.get(i)));
			tooltipHeight = addLineSpacing(tooltipHeight, i, textLinesWrapped.size());
		}
		renderTooltip = true;
	}

	private static List<String> wrapText(String text, int maxWidthInChars) {
		List<String> lines = new ArrayList<>();
		String remaining = text;
		while (remaining.length() > maxWidthInChars) {
			int splitAt = remaining.lastIndexOf(' ', maxWidthInChars);
			if (splitAt <= 0) {
				splitAt = maxWidthInChars;
			}
			lines.add(remaining.substring(0, splitAt).trim());
			remaining = remaining.substring(splitAt).trim();
		}
		if (!remaining.isEmpty()) {
			lines.add(remaining);
		}
		return lines;
	}

	private int addLineSpacing(int height, int lineNumber, int totalLines) {
		if (lineNumber + 1 == totalLines) {
			height += 8;
		} else {
			height += 10;
		}
		return height;
	}

	public void setTooltipIfFound(String name) {
		String tooltipFound = null;
		String tooltipCheck;
		int endIndex = name.lastIndexOf('.');
		if (endIndex > 0) {
			tooltipCheck = name.substring(0, endIndex) + ".*.tooltip";
			if (isTooltipAvailable(tooltipCheck)) {
				tooltipFound = tooltipCheck;
			}
		}
		tooltipCheck = name + ".tooltip";
		if (isTooltipAvailable(tooltipCheck)) {
			tooltipFound = tooltipCheck;
		}

		if (tooltipFound != null) {
			addTooltip(tooltipFound);
		}
	}

	private boolean isTooltipAvailable(String key) {
		String translated = I18n.get(key);
		return !translated.equals(key);
	}

	public boolean selected() {
		return selected;
	}

	public void setSelected(boolean selected) {
		this.selected = selected;
	}
}
