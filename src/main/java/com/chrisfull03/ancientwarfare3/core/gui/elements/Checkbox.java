package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase.ActivationEvent;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public class Checkbox extends GuiElement {
	private boolean pressed = false;
	private boolean checked = false;
	protected String label;

	public Checkbox(int topLeftX, int topLeftY, int width, int height, String label) {
		super(topLeftX, topLeftY, width, height);
		this.label = label != null ? I18n.get(label) : null;
		if (label != null) {
			setTooltipIfFound(label);
		}
		addNewListener(new Listener(Listener.MOUSE_UP) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				if (pressed && visible && enabled && isMouseOverElement(evt.mx, evt.my)) {
					Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
					checked = !checked;
					onToggled();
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

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (visible) {
			int y = enabled ? isMouseOverElement(mouseX, mouseY) ? 200 : 160 : 120;
			int x = checked ? 40 : 0;
			RenderTools.renderQuarteredTexture(graphics, widgetTexture1, 256, 256, x, y, 40, 40,
					renderX, renderY, width, height);

			if (label != null) {
				int v = (height - 8) / 2;
				graphics.drawString(Minecraft.getInstance().font, label, renderX + width + 2, renderY + v, 0xffffffff, true);
			}
		}
	}

	public void onToggled() {}

	public void setChecked(boolean val) {
		checked = val;
	}

	public boolean checked() {
		return checked;
	}
}
