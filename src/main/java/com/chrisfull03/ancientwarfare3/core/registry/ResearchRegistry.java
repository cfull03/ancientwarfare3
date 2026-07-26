package com.chrisfull03.ancientwarfare3.core.registry;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.crafting.OreDictMappings;
import com.chrisfull03.ancientwarfare3.core.research.ResearchGoal;
import com.chrisfull03.ancientwarfare3.core.research.ResearchResource;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ResearchRegistry {
	private static final Map<String, ResearchGoal> RESEARCH_GOALS = new HashMap<>();

	private ResearchRegistry() {}

	@Nullable
	public static ResearchGoal getResearch(String researchName) {
		return RESEARCH_GOALS.get(researchName);
	}

	public static boolean researchExists(String researchName) {
		return RESEARCH_GOALS.containsKey(researchName);
	}

	public static Collection<ResearchGoal> getAllResearchGoals() {
		return RESEARCH_GOALS.values();
	}

	public static void clear() {
		RESEARCH_GOALS.clear();
	}

	public static class ResearchParser implements IRegistryDataParser {
		@Override
		public String getName() {
			return "research";
		}

		@Override
		public void parse(JsonObject json) {
			String name = GsonHelper.getAsString(json, "name");
			int time = GsonHelper.getAsInt(json, "time");
			Set<String> dependencies = getDependencies(json);
			List<ResearchResource> resources = getResources(json);
			RESEARCH_GOALS.put(name, new ResearchGoal(name, dependencies, resources, time));
		}

		private List<ResearchResource> getResources(JsonObject json) {
			List<ResearchResource> resources = new ArrayList<>();
			if (!json.has("resources")) {
				return resources;
			}
			JsonArray res = GsonHelper.getAsJsonArray(json, "resources");
			for (JsonElement element : res) {
				JsonObject obj = element.getAsJsonObject();
				String type = GsonHelper.getAsString(obj, "type");
				int count = GsonHelper.getAsInt(obj, "count", 1);
				if ("ancientwarfare:item_count".equals(type) && obj.has("item")) {
					ResourceLocation itemId = ResourceLocation.parse(GsonHelper.getAsString(obj, "item"));
					resources.add(ResearchResource.ofItem(itemId, count));
				} else if ("ancientwarfare:ore_dict_count".equals(type) && obj.has("ore")) {
					String ore = GsonHelper.getAsString(obj, "ore");
					TagKey<Item> tag = OreDictMappings.toTag(ore);
					if (tag != null) {
						resources.add(ResearchResource.ofTag(tag, count));
					} else {
						AncientWarfareCore.LOG.warn("Unhandled research ore dict entry '{}' in {}", ore, name(json));
					}
				}
			}
			return resources;
		}

		private String name(JsonObject json) {
			return GsonHelper.getAsString(json, "name", "?");
		}

		private Set<String> getDependencies(JsonObject json) {
			Set<String> deps = new HashSet<>();
			if (!json.has("dependencies")) {
				return deps;
			}
			for (JsonElement element : GsonHelper.getAsJsonArray(json, "dependencies")) {
				deps.add(element.getAsString());
			}
			return deps;
		}

	}
}
