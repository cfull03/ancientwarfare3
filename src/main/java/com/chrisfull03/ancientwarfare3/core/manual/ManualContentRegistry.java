package com.chrisfull03.ancientwarfare3.core.manual;

import com.chrisfull03.ancientwarfare3.core.registry.IRegistryDataParser;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.util.GsonHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public final class ManualContentRegistry {
	private ManualContentRegistry() {}

	private static final Map<String, List<IContentElement>> ENGLISH_CATEGORY_CONTENTS = new HashMap<>();
	private static final Map<String, List<IContentElement>> CATEGORY_CONTENTS = new HashMap<>();

	public static List<IContentElement> getCategoryContent(String category) {
		if (CATEGORY_CONTENTS.containsKey(category)) {
			return CATEGORY_CONTENTS.get(category);
		}
		if (ENGLISH_CATEGORY_CONTENTS.containsKey(category)) {
			return ENGLISH_CATEGORY_CONTENTS.get(category);
		}
		return Collections.emptyList();
	}

	public static void clearContents() {
		ENGLISH_CATEGORY_CONTENTS.clear();
		CATEGORY_CONTENTS.clear();
	}

	public static class ManualContentParser implements IRegistryDataParser {
		private static final IContentElement EMPTY_ELEMENT = new IContentElement() {};

		@Override
		public String getName() {
			return "manual_content";
		}

		@Override
		public void parse(JsonObject json) {
			String lang = GsonHelper.getAsString(json, "lang").toLowerCase();
			String currentLang = Minecraft.getInstance().getLanguageManager().getSelected().toLowerCase();
			if (!lang.equals("en_us") && !lang.equals(currentLang)) {
				return;
			}
			String category = GsonHelper.getAsString(json, "category");
			List<IContentElement> contents = new ArrayList<>();
			if (lang.equals("en_us") && !currentLang.equals(lang)) {
				ENGLISH_CATEGORY_CONTENTS.put(category, contents);
			} else {
				CATEGORY_CONTENTS.put(category, contents);
			}

			JsonArray elements = GsonHelper.getAsJsonArray(json, "content");
			for (JsonElement el : elements) {
				JsonObject elementJson = GsonHelper.convertToJsonObject(el, "");
				contents.add(parseElement(elementJson));
			}
		}

		private IContentElement parseElement(JsonObject elementJson) {
			String contentType = GsonHelper.getAsString(elementJson, "content_type");
			return switch (contentType) {
				case "text" -> TextElement.parse(elementJson);
				case "heading" -> HeadingElement.parse(elementJson);
				case "toc_list" -> TableOfContentsElement.parse(elementJson);
				case "image" -> ImageElement.parse(elementJson);
				case "item" -> ItemElement.parse(elementJson);
				default -> EMPTY_ELEMENT;
			};
		}
	}
}
