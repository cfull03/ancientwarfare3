package com.chrisfull03.ancientwarfare3.core.gui.elements;

import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase.ActivationEvent;
import com.chrisfull03.ancientwarfare3.core.gui.Listener;
import com.chrisfull03.ancientwarfare3.core.interfaces.IWidgetSelection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/*
 * Text input field
 * height = 12px
 *
 * @author Shadowmage
 */
public class Text extends GuiElement {

	TextValidator textValidator = new TextValidator();
	IWidgetSelection selector;
	String text;
	int cursorIndex;

	public Text(int topLeftX, int topLeftY, int width, String defaultText, IWidgetSelection selector) {
		super(topLeftX, topLeftY, width, 12);
		if (defaultText == null) {
			defaultText = "";
		}
		this.text = defaultText;
		this.cursorIndex = text.length();
		this.selector = selector;
		this.addDefaultListeners();
		addAllowedChars();
	}

	protected void addAllowedChars() {
		this.textValidator.addValidChars(allowedChars);
		this.textValidator.addValidChars(allowedCharSymbols);
		this.textValidator.addValidChars(allowedNums);
		this.textValidator.addValidChars(allowedNumSymbols);
	}

	protected void addDefaultListeners() {
		this.addNewListener(new Listener(Listener.MOUSE_UP) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				if (enabled && visible && isMouseOverElement(evt.mx, evt.my)) {
					if (selected && evt.mButton == 1) {
						String oldText = text;
						setText("");
						onTextUpdated(oldText, text);
						return false;
					}
					setSelected(true);
					selector.onWidgetSelected(Text.this);
					cursorIndex = text.length();
				} else {
					if (selected) {
						selector.onWidgetDeselected(Text.this);
					}
					setSelected(false);
				}
				return true;
			}
		});

		this.addNewListener(new Listener(Listener.KEY_DOWN) {
			@Override
			public boolean onEvent(GuiElement widget, ActivationEvent evt) {
				if (enabled && visible && selected) {
					handleKeyInput(evt.key, evt.ch);
				}
				return true;
			}
		});
	}

	/*
	 * Called directly after character input updates or text changes from
	 * delete/backspace the new text has already been set.<br>
	 * Any references to this.text will return the newtext old test is passed in
	 * as a param so that it may be validated / reset to the previous text (cursor
	 * position will need manual updating)<br>
	 * Anonymous/Subclasses can override/implement this method for specialized
	 * callback-type functionality.
	 */
	public void onTextUpdated(String oldText, String newText) {

	}

	public void removeAllowedChars(char... chars) {
		for (char ch : chars) {
			this.textValidator.removeValidChar(ch);
		}
	}

	public void setAllowedChars(Set<Character> allowedChars) {
		this.textValidator = new TextValidator(allowedChars);
	}

	public void setAllowedChars(char[] chars) {
		this.textValidator = new TextValidator(chars);
	}

	protected void handleKeyInput(int keyCode, char ch) {
		boolean handled = false;
		switch (keyCode) {
			case GLFW.GLFW_KEY_LEFT: {
				handled = true;
				cursorIndex--;
				if (cursorIndex < 0) {
					cursorIndex = 0;
				}
			}
			break;
			case GLFW.GLFW_KEY_RIGHT: {
				handled = true;
				cursorIndex++;
				if (cursorIndex > text.length()) {
					cursorIndex = text.length();
				}
			}
			break;
			case GLFW.GLFW_KEY_ENTER:
			case GLFW.GLFW_KEY_KP_ENTER: {
				handled = true;
				onEnterPressed();
			}
			break;
			case GLFW.GLFW_KEY_BACKSPACE: {
				handled = true;
				handleBackspaceAction();
			}
			break;
			case GLFW.GLFW_KEY_DELETE: {
				handled = true;
				handleDeleteAction();
			}
			break;
			case GLFW.GLFW_KEY_HOME: {
				handled = true;
				cursorIndex = 0;
			}
			break;
			case GLFW.GLFW_KEY_END: {
				handled = true;
				cursorIndex = text.length();
			}
			break;
			case GLFW.GLFW_KEY_ESCAPE: {
				handled = true;
				this.selected = false;
				this.selector.onWidgetDeselected(this);
			}
			break;
		}
		if (!handled && ch != '\0') {
			handleCharacter(ch);
		}
	}

	/*
	 * Anonymous classes should override this to handle enter-key pressed
	 * inner classes can also override this for default enter-key pressed action
	 */
	protected void onEnterPressed() {

	}

	protected void handleDeleteAction() {
		if (cursorIndex < text.length()) {
			StringBuilder newText = new StringBuilder();
			for (int i = 0; i < text.length(); i++) {
				if (i == cursorIndex) {
					continue;
				}
				newText.append(text.charAt(i));
			}
			String oldText = text;
			text = newText.toString();
			onTextUpdated(oldText, text);
		}
	}

	protected void handleBackspaceAction() {
		if (cursorIndex > 0) {
			StringBuilder newText = new StringBuilder();
			for (int i = 0; i < text.length(); i++) {
				if (i == cursorIndex - 1) {
					continue;
				}
				newText.append(text.charAt(i));
			}
			cursorIndex--;
			String oldText = text;
			setText(newText.toString());
			onTextUpdated(oldText, text);
		}
	}

	protected void handleCharacter(char ch) {
		if (isAllowedCharacter(ch)) {
			StringBuilder newText = new StringBuilder();
			for (int i = 0; i <= text.length(); i++) {
				if (i == cursorIndex) {
					newText.append(ch);
				}
				if (i < text.length()) {
					newText.append(text.charAt(i));
				}
			}
			String oldText = text;
			text = newText.toString();
			onTextUpdated(oldText, text);
			cursorIndex++;
		}
	}

	protected static char[] allowedChars = new char[] {'a',
			'b',
			'c',
			'd',
			'e',
			'f',
			'g',
			'h',
			'i',
			'j',
			'k',
			'l',
			'm',
			'n',
			'o',
			'p',
			'q',
			'r',
			's',
			't',
			'u',
			'v',
			'w',
			'x',
			'y',
			'z',
			'A',
			'B',
			'C',
			'D',
			'E',
			'F',
			'G',
			'H',
			'I',
			'J',
			'K',
			'L',
			'M',
			'N',
			'O',
			'P',
			'Q',
			'R',
			'S',
			'T',
			'U',
			'V',
			'W',
			'X',
			'Y',
			'Z',};

	protected static char[] allowedCharSymbols = new char[] {' ',
			'!',
			'#',
			'$',
			'%',
			'^',
			'&',
			'*',
			'(',
			')',
			'_',
			'-',
			'+',
			'=',
			'{',
			'}',
			'[',
			']',
			':',
			';',
			'"',
			'\'',
			',',
			'<',
			'.',
			'>',
			'/',
			'?',
			'@'};

	protected static char[] allowedNums = new char[] {'1', '2', '3', '4', '5', '6', '7', '8', '9', '0'};
	protected static char[] allowedNumSymbols = new char[] {'.', '-'};

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (!visible) {
			return;
		}

		graphics.fill(renderX, renderY, renderX + width, renderY + height, 0xFFE6E6E6);
		graphics.fill(renderX + 1, renderY + 1, renderX + width - 1, renderY + height - 1, 0xFF000000);

		var font = Minecraft.getInstance().font;
		graphics.drawString(font, text, renderX + 2, renderY + 2, enabled ? 0xffffffff : 0xFFA9A9A9, false);

		if (selected) {
			int cursorPos = Math.min(cursorIndex, text.length());
			int w = font.width(text.substring(0, cursorPos));
			graphics.drawString(font, "_", renderX + 2 + w, renderY + 3, 0xffff0000, false);
		}
	}

	public void setText(String text) {
		if (text == null) {
			text = "";
		}
		String in = text;
		text = "";
		for (int i = 0; i < in.length(); i++) {
			if (isAllowedCharacter(in.charAt(i))) {
				text = text + in.charAt(i);
			}
		}
		this.text = text;
		if (cursorIndex > text.length()) {
			cursorIndex = text.length();
		}
	}

	public void addAllowedChar(char ch) {
		this.textValidator.addValidChar(ch);
	}

	protected boolean isAllowedCharacter(char ch) {
		return this.textValidator.isCharValid(ch);
	}

	public String getText() {
		return text;
	}

	public static class TextValidator {

		Set<Character> validChars = new HashSet<>();

		public TextValidator() {
		}

		public TextValidator(char[] chars) {
			for (char ch : chars) {
				validChars.add(ch);
			}
		}

		public TextValidator(Set<Character> chars) {
			validChars.addAll(chars);
		}

		public void addValidChar(char ch) {
			validChars.add(ch);
		}

		public void addValidChars(char[] chars) {
			for (char ch : chars) {
				validChars.add(ch);
			}
		}

		public boolean isCharValid(char ch) {
			return validChars.contains(ch);
		}

		public void removeValidChar(char ch) {
			validChars.remove(ch);
		}

		public void clearAllowedChars() {
			validChars.clear();
		}
	}
}
