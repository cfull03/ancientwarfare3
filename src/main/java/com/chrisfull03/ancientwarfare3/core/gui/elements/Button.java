package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase.ActivationEvent;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public class Button extends GuiElement {
	private boolean pressed = false;
	protected String text;
	protected int textX;
	protected int textY;

	public Button(int topLeftX, int topLeftY, int width, int height, String text) {
		super(topLeftX, topLeftY, width, height);
		setText(text);
		setTooltipIfFound(text);
		addNewListener(new Listener(Listener.MOUSE_UP) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				if (pressed && enabled && visible && isMouseOverElement(evt.mx, evt.my)) {
					Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
					onPressed(evt.mButton);
				}
				pressed = false;
				return true;
			}
		});
		addNewListener(new Listener(Listener.MOUSE_DOWN) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				if (enabled && visible && isMouseOverElement(evt.mx, evt.my)) {
					pressed = true;
				}
				return true;
			}
		});
	}

	public final void setText(String text) {
		this.text = I18n.get(text);
		int tw = Minecraft.getInstance().font.width(this.text);
		if (tw > width) {
			width = tw;
		}
		textX = (width - tw) / 2;
		textY = (height - 8) / 2;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (visible) {
			int startY = enabled ? isMouseOverElement(mouseX, mouseY) ? 80 : 40 : 0;
			int textColor = startY == 80 ? 0xa0a0a0ff : 0xffffffff;
			RenderTools.renderQuarteredTexture(graphics, widgetTexture1, 256, 256, 0, startY, 256, 40,
					renderX, renderY, width, height);
			graphics.drawString(Minecraft.getInstance().font, text, renderX + textX, renderY + textY, textColor, true);
		}
	}

	protected void onPressed() {}

	protected void onPressed(int mButton) {
		onPressed();
	}
}
