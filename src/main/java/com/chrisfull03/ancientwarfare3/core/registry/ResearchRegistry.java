package com.chrisfull03.ancientwarfare3.core.registry;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.research.ResearchGoal;
import com.chrisfull03.ancientwarfare3.core.research.ResearchResource;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.Registries;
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
					TagKey<Item> tag = mapOreDictToTag(ore);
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

		@Nullable
		private static TagKey<Item> mapOreDictToTag(String ore) {
			return switch (ore) {
				case "paper" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:papers"));
				case "stickWood" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:rods/wooden"));
				case "torch" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("minecraft", "torches"));
				case "ingotIron" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:ingots/iron"));
				case "ingotGold" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:ingots/gold"));
				case "ingotSteel" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "ingots/steel"));
				case "dustRedstone" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:dusts/redstone"));
				case "gemDiamond" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:gems/diamond"));
				case "stone" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:stones"));
				case "cobblestone" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:cobblestones"));
				case "logWood" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:logs/wooden"));
				case "plankWood" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:planks/wooden"));
				case "gearWood" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "gears/wooden"));
				case "gearIron" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "gears/iron"));
				case "gearSteel" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "gears/steel"));
				default -> null;
			};
		}
	}
}
