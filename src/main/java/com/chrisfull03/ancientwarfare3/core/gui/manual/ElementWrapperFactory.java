package com.chrisfull03.ancientwarfare3.core.gui.manual;

import com.chrisfull03.ancientwarfare3.core.gui.manual.elements.BaseElementWrapper;
import com.chrisfull03.ancientwarfare3.core.gui.manual.elements.HeadingElementWrapper;
import com.chrisfull03.ancientwarfare3.core.gui.manual.elements.ImageElementWrapper;
import com.chrisfull03.ancientwarfare3.core.gui.manual.elements.ItemElementWrapper;
import com.chrisfull03.ancientwarfare3.core.gui.manual.elements.TableOfContentsWrapper;
import com.chrisfull03.ancientwarfare3.core.gui.manual.elements.TextElementWrapper;
import com.chrisfull03.ancientwarfare3.core.manual.HeadingElement;
import com.chrisfull03.ancientwarfare3.core.manual.IContentElement;
import com.chrisfull03.ancientwarfare3.core.manual.ImageElement;
import com.chrisfull03.ancientwarfare3.core.manual.ItemElement;
import com.chrisfull03.ancientwarfare3.core.manual.TableOfContentsElement;
import com.chrisfull03.ancientwarfare3.core.manual.TextElement;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
public final class ElementWrapperFactory {
	private ElementWrapperFactory() {}

	private static final Set<ElementWrapperMapping<?>> MAPPINGS = Set.of(
			new ElementWrapperMapping<>(TextElement.class, new TextElementWrapper.Creator()),
			new ElementWrapperMapping<>(HeadingElement.class, new HeadingElementWrapper.Creator()),
			new ElementWrapperMapping<>(TableOfContentsElement.class, new TableOfContentsWrapper.Creator()),
			new ElementWrapperMapping<>(ImageElement.class, new ImageElementWrapper.Creator()),
			new ElementWrapperMapping<>(ItemElement.class, new ItemElementWrapper.Creator())
	);

	@SuppressWarnings("unchecked")
	public static <T extends IContentElement> List<BaseElementWrapper<T>> create(GuiManual gui, int topLeftY, int width,
			int remainingPageHeight, int emptyPageHeight, T element) {
		return MAPPINGS.stream().filter(m -> m.matches(element)).findFirst()
				.map(m -> ((ElementWrapperMapping<T>) m).construct(gui, topLeftY, width, remainingPageHeight, emptyPageHeight, element))
				.orElse(Collections.emptyList());
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	public static List<List<BaseElementWrapper>> getPagedWrappedContent(GuiManual gui, List<IContentElement> elements,
			int width, int pageHeight) {
		List<List<BaseElementWrapper>> pagedWrappers = new ArrayList<>();
		int currentY = 0;
		List<BaseElementWrapper> currentPageWrappers = addNewPage(pagedWrappers);
		List<KeepEntry> keepTogether = new ArrayList<>();

		for (IContentElement element : elements) {
			List<BaseElementWrapper<IContentElement>> pageElements =
					create(gui, currentY, width, pageHeight - currentY, pageHeight, element);

			if (!pageElements.isEmpty() && pageElements.getFirst().shouldKeepWithNext()) {
				keepTogether.add(new KeepEntry(element, pageElements));
				currentY += pageElements.getFirst().getHeight();
				continue;
			} else if (!keepTogether.isEmpty()) {
				pageElements = addAllToKeepAndClearCurrent(keepTogether, element, pageElements);
				currentY = addKeepToCurrentElements(gui, width, pageHeight, keepTogether, pageElements);
				keepTogether.clear();
			}

			for (BaseElementWrapper wrapper : pageElements) {
				if (!currentPageWrappers.isEmpty() && wrapper.getTopLeftY() == 0) {
					currentPageWrappers = addNewPage(pagedWrappers);
					currentY = 0;
				}
				currentPageWrappers.add(wrapper);
				currentY += wrapper.getHeight();
			}
		}
		return pagedWrappers;
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static int addKeepToCurrentElements(GuiManual gui, int width, int pageHeight, List<KeepEntry> keepTogether,
			List<BaseElementWrapper<IContentElement>> pageElements) {
		boolean recalculateY = !areOnTheSamePage(keepTogether);
		if (recalculateY) {
			return recalculateYPositions(gui, width, pageHeight, keepTogether, pageElements);
		}
		keepTogether.stream().map(KeepEntry::wrappers).forEach(pageElements::addAll);
		return pageElements.getFirst().getTopLeftY();
	}

	private static List<BaseElementWrapper<IContentElement>> addAllToKeepAndClearCurrent(List<KeepEntry> keepTogether,
			IContentElement element, List<BaseElementWrapper<IContentElement>> pageElements) {
		keepTogether.add(new KeepEntry(element, List.copyOf(pageElements)));
		return new ArrayList<>();
	}

	private static int recalculateYPositions(GuiManual gui, int width, int pageHeight, List<KeepEntry> keepTogether,
			List<BaseElementWrapper<IContentElement>> pageElements) {
		int updatedY = 0;
		for (KeepEntry el : keepTogether) {
			List<BaseElementWrapper<IContentElement>> els =
					create(gui, updatedY, width, pageHeight - updatedY, pageHeight, el.element());
			if (!els.isEmpty()) {
				updatedY += els.getLast().getHeight();
			}
			pageElements.addAll(els);
		}
		return updatedY;
	}

	private static boolean areOnTheSamePage(List<KeepEntry> keepTogether) {
		int currentY = 0;
		for (KeepEntry element : keepTogether) {
			List<BaseElementWrapper<IContentElement>> wrappers = element.wrappers();
			if (wrappers.isEmpty()) {
				continue;
			}
			if (wrappers.getFirst().getTopLeftY() < currentY) {
				return false;
			}
			if (!wrappers.getFirst().shouldKeepWithNext()) {
				return true;
			}
			currentY = wrappers.getFirst().getTopLeftY();
		}
		return true;
	}

	@SuppressWarnings("rawtypes")
	private static List<BaseElementWrapper> addNewPage(List<List<BaseElementWrapper>> pagedWrappers) {
		List<BaseElementWrapper> currentPageWrappers = new ArrayList<>();
		pagedWrappers.add(currentPageWrappers);
		return currentPageWrappers;
	}

	private record KeepEntry(IContentElement element, List<BaseElementWrapper<IContentElement>> wrappers) {}

	private static class ElementWrapperMapping<T extends IContentElement> {
		private final Class<T> elementClass;
		private final IElementWrapperCreator<T> creator;

		private ElementWrapperMapping(Class<T> elementClass, IElementWrapperCreator<T> creator) {
			this.elementClass = elementClass;
			this.creator = creator;
		}

		public boolean matches(IContentElement element) {
			return elementClass.isInstance(element);
		}

		public List<BaseElementWrapper<T>> construct(GuiManual gui, int topLeftY, int width, int remainingPageHeight,
				int emptyPageHeight, T element) {
			return creator.construct(gui, topLeftY, width, remainingPageHeight, emptyPageHeight, element);
		}
	}
}
