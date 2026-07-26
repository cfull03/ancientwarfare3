package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.awt.Color;

@OnlyIn(Dist.CLIENT)
public abstract class TextButton extends GuiElement {
	private final String text;
	private final Color colorOutOfFocus;
	private final Color colorInFocus;
	private boolean pressed = false;

	protected TextButton(int topLeftX, int topLeftY, int width, int height, String text, Color colorOutOfFocus,
			Color colorInFocus) {
		super(topLeftX, topLeftY, width, height);
		this.text = text;
		this.colorOutOfFocus = colorOutOfFocus;
		this.colorInFocus = colorInFocus;

		addNewListener(new Listener(Listener.MOUSE_UP) {
			@Override
			public boolean onEvent(GuiElement widget, GuiContainerBase.ActivationEvent evt) {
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
			public boolean onEvent(GuiElement widget, GuiContainerBase.ActivationEvent evt) {
				if (enabled && visible && isMouseOverElement(evt.mx, evt.my)) {
					pressed = true;
				}
				return true;
			}
		});
	}

	protected abstract void onPressed(int mButton);

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (visible) {
			Color color = isMouseOverElement(mouseX, mouseY) ? colorInFocus : colorOutOfFocus;
			graphics.drawString(Minecraft.getInstance().font, text, renderX, renderY, color.getRGB(), false);
		}
	}
}
