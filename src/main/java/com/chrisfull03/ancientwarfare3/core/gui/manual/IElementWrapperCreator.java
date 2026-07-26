package com.chrisfull03.ancientwarfare3.core.gui.manual;

import com.chrisfull03.ancientwarfare3.core.gui.manual.elements.BaseElementWrapper;
import com.chrisfull03.ancientwarfare3.core.manual.IContentElement;

import java.util.List;

public interface IElementWrapperCreator<T extends IContentElement> {
	List<BaseElementWrapper<T>> construct(GuiManual gui, int topLeftY, int width, int remainingPageHeight,
			int emptyPageHeight, T element);
}
