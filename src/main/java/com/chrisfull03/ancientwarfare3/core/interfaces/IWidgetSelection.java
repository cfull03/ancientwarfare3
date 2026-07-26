package com.chrisfull03.ancientwarfare3.core.interfaces;

import com.chrisfull03.ancientwarfare3.core.gui.elements.GuiElement;

public interface IWidgetSelection {
	void onWidgetSelected(GuiElement element);

	void onWidgetDeselected(GuiElement element);
}
