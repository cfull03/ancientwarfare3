package com.chrisfull03.ancientwarfare3.core.registry;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.crafting.OreDictMappings;
import com.chrisfull03.ancientwarfare3.core.research.ResearchGoal;
import com.chrisfull03.ancientwarfare3.core.research.ResearchResource;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
			List<ResearchResource> resources = getResources(json, name);
			RESEARCH_GOALS.put(name, new ResearchGoal(name, dependencies, resources, time));
		}

		private List<ResearchResource> getResources(JsonObject json, String researchName) {
			List<ResearchResource> resources = new ArrayList<>();
			if (!json.has("resources")) {
				return resources;
			}
			JsonArray res = GsonHelper.getAsJsonArray(json, "resources");
			for (JsonElement element : res) {
				if (!element.isJsonObject()) {
					continue;
				}
				JsonObject obj = element.getAsJsonObject();
				int count = GsonHelper.getAsInt(obj, "count", 1);
				ResearchResource resource = parseResource(obj, count, researchName);
				if (resource != null) {
					resources.add(resource);
				}
			}
			return resources;
		}

		@Nullable
		private ResearchResource parseResource(JsonObject obj, int count, String researchName) {
			String type = obj.has("type") ? GsonHelper.getAsString(obj, "type") : "";

			if ("ancientwarfare:ore_dict_count".equals(type) || (type.isEmpty() && obj.has("ore"))) {
				String ore = GsonHelper.getAsString(obj, "ore");
				Ingredient ingredient = OreDictMappings.toIngredient(ore);
				if (ingredient == null || ingredient.isEmpty()) {
					AncientWarfareCore.LOG.warn("Unhandled research ore dict entry '{}' in {}", ore, researchName);
					return null;
				}
				return ResearchResource.of(ingredient, count);
			}

			if ("ancientwarfare:item_count".equals(type) || obj.has("item")) {
				if (!obj.has("item")) {
					return null;
				}
				ResourceLocation itemId = resolveItemId(
						GsonHelper.getAsString(obj, "item"),
						obj.has("data") ? GsonHelper.getAsInt(obj, "data") : -1);
				Optional<Item> item = BuiltInRegistries.ITEM.getOptional(itemId);
				if (item.isEmpty() || item.get() == Items.AIR) {
					AncientWarfareCore.LOG.warn("Missing research item '{}' in {}", itemId, researchName);
					return null;
				}
				return ResearchResource.of(Ingredient.of(item.get()), count);
			}

			AncientWarfareCore.LOG.warn("Unhandled research resource entry in {}: {}", researchName, obj);
			return null;
		}

		/**
		 * AW2 used damage/meta on some vanilla items (e.g. coal:1 = charcoal).
		 */
		private static ResourceLocation resolveItemId(String itemId, int data) {
			if ("minecraft:coal".equals(itemId) && data == 1) {
				return ResourceLocation.parse("minecraft:charcoal");
			}
			if ("minecraft:map".equals(itemId)) {
				return ResourceLocation.parse("minecraft:map");
			}
			if ("minecraft:dye".equals(itemId)) {
				return switch (data) {
					case 0 -> ResourceLocation.parse("minecraft:black_dye");
					case 1 -> ResourceLocation.parse("minecraft:red_dye");
					case 2 -> ResourceLocation.parse("minecraft:green_dye");
					case 3 -> ResourceLocation.parse("minecraft:brown_dye");
					case 4 -> ResourceLocation.parse("minecraft:blue_dye");
					case 5 -> ResourceLocation.parse("minecraft:purple_dye");
					case 6 -> ResourceLocation.parse("minecraft:cyan_dye");
					case 7 -> ResourceLocation.parse("minecraft:light_gray_dye");
					case 8 -> ResourceLocation.parse("minecraft:gray_dye");
					case 9 -> ResourceLocation.parse("minecraft:pink_dye");
					case 10 -> ResourceLocation.parse("minecraft:lime_dye");
					case 11 -> ResourceLocation.parse("minecraft:yellow_dye");
					case 12 -> ResourceLocation.parse("minecraft:light_blue_dye");
					case 13 -> ResourceLocation.parse("minecraft:magenta_dye");
					case 14 -> ResourceLocation.parse("minecraft:orange_dye");
					case 15 -> ResourceLocation.parse("minecraft:white_dye");
					default -> ResourceLocation.parse(itemId);
				};
			}
			return ResourceLocation.parse(itemId);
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
