package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase.ActivationEvent;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.util.RenderTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TexturedButton extends GuiElement {

	private final TextureSet textureSet;
	private boolean pressed = false;

	public TexturedButton(int topLeftX, int topLeftY, TextureSet textureSet) {
		super(topLeftX, topLeftY, textureSet.getWidth(), textureSet.getHeight());
		this.textureSet = textureSet;
		this.addNewListener(new Listener(Listener.MOUSE_UP) {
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
		this.addNewListener(new Listener(Listener.MOUSE_DOWN) {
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
			boolean mouseOver = isMouseOverElement(mouseX, mouseY);
			Texture texture = enabled ? mouseOver ? textureSet.getHighlighted() : textureSet.getEnabled() : textureSet.getDisabled();
			RenderTools.renderQuarteredTexture(graphics, widgetTexture1, 256, 256, texture.getU(), texture.getV(),
					textureSet.getWidth(), textureSet.getHeight(), renderX, renderY, width, height);
		}
	}

	protected void onPressed() {
	}

	protected void onPressed(int mButton) {
		onPressed();
	}

	public enum TextureSet {
		LEFT_ARROW(Texture.LEFT_ARROW_DISABLED, Texture.LEFT_ARROW_ENABLED, Texture.LEFT_ARROW_HIGHLIGHTED, 10, 16),
		RIGHT_ARROW(Texture.RIGHT_ARROW_DISABLED, Texture.RIGHT_ARROW_ENABLED, Texture.RIGHT_ARROW_HIGHLIGHTED, 10, 16);

		private final Texture disabled;
		private final Texture enabled;
		private final Texture highlighted;
		private final int width;
		private final int height;

		TextureSet(Texture disabled, Texture enabled, Texture highlighted, int width, int height) {
			this.disabled = disabled;
			this.enabled = enabled;
			this.highlighted = highlighted;
			this.width = width;
			this.height = height;
		}

		public Texture getDisabled() {
			return disabled;
		}

		public Texture getEnabled() {
			return enabled;
		}

		public Texture getHighlighted() {
			return highlighted;
		}

		public int getWidth() {
			return width;
		}

		public int getHeight() {
			return height;
		}
	}

	private enum Texture {
		LEFT_ARROW_DISABLED(170, 121), LEFT_ARROW_ENABLED(190, 121), LEFT_ARROW_HIGHLIGHTED(210, 121),
		RIGHT_ARROW_DISABLED(180, 121), RIGHT_ARROW_ENABLED(200, 121), RIGHT_ARROW_HIGHLIGHTED(220, 121);

		private final int u;
		private final int v;

		Texture(int u, int v) {
			this.u = u;
			this.v = v;
		}

		public int getU() {
			return u;
		}

		public int getV() {
			return v;
		}
	}
}
