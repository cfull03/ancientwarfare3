package com.chrisfull03.ancientwarfare3.core.crafting;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreItems;
import com.chrisfull03.ancientwarfare3.core.item.ItemBackpack;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.locating.IModFile;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Loads AW2-format research recipe JSON from {@code assets/ancientwarfare/research_recipes/**}.
 */
public final class ResearchRecipeLoader {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	private ResearchRecipeLoader() {
	}

	public static LoadStats load() {
		LoadStats stats = new LoadStats();
		IModFileInfo modInfo = ModList.get().getModFileById(AncientWarfareCore.MOD_ID);
		if (modInfo == null) {
			AncientWarfareCore.LOG.error("Could not locate mod file for research recipe loading");
			return stats;
		}
		IModFile modFile = modInfo.getFile();
		Path root = modFile.findResource("assets", AncientWarfareCore.MOD_ID, "research_recipes");
		if (!Files.exists(root)) {
			AncientWarfareCore.LOG.warn("Research recipes path missing: {}", root);
			return stats;
		}

		Map<String, Ingredient> constants = loadConstants(root, stats);
		try (Stream<Path> walk = Files.walk(root)) {
			walk.filter(path -> path.toString().endsWith(".json"))
					.filter(path -> !path.getFileName().toString().startsWith("_"))
					.forEach(path -> parseRecipeFile(root, path, constants, stats));
		} catch (IOException e) {
			AncientWarfareCore.LOG.error("Failed walking research recipes path {}", root, e);
		}

		AncientWarfareCore.LOG.info(
				"Research recipes: {} loaded, {} skipped (missing research={}, missing result={}, parse/ingredient={})",
				stats.loaded, stats.skipped, stats.missingResearch, stats.missingResult, stats.parseErrors);
		return stats;
	}

	private static Map<String, Ingredient> loadConstants(Path root, LoadStats stats) {
		Map<String, Ingredient> constants = new HashMap<>();
		Path constantsPath = root.resolve("_constants.json");
		if (!Files.exists(constantsPath)) {
			AncientWarfareCore.LOG.warn("Missing research recipe _constants.json");
			return constants;
		}
		try (BufferedReader reader = Files.newBufferedReader(constantsPath)) {
			JsonArray array = GSON.fromJson(reader, JsonArray.class);
			if (array == null) {
				return constants;
			}
			for (JsonElement element : array) {
				if (!element.isJsonObject()) {
					continue;
				}
				JsonObject obj = element.getAsJsonObject();
				String name = GsonHelper.getAsString(obj, "name");
				if (!obj.has("ingredient")) {
					stats.unresolvedConstants.add(name);
					continue;
				}
				Ingredient ingredient = parseIngredient(obj.get("ingredient"), constants, null);
				if (ingredient == null) {
					stats.unresolvedConstants.add(name);
					AncientWarfareCore.LOG.warn("Unresolved research recipe constant '{}'", name);
				} else {
					constants.put(name, ingredient);
				}
			}
		} catch (IOException | JsonParseException e) {
			AncientWarfareCore.LOG.error("Failed loading research recipe constants", e);
		}

		// Recipes reference #DYEYELLOW but constants file omits it
		constants.putIfAbsent("DYEYELLOW", Ingredient.of(net.neoforged.neoforge.common.Tags.Items.DYES_YELLOW));
		return constants;
	}

	private static void parseRecipeFile(Path root, Path file, Map<String, Ingredient> constants, LoadStats stats) {
		String relative = root.relativize(file).toString().replace('\\', '/');
		String name = relative.substring(0, relative.length() - ".json".length());
		ResourceLocation key = ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, name);

		try (BufferedReader reader = Files.newBufferedReader(file)) {
			JsonObject json = GSON.fromJson(reader, JsonObject.class);
			if (json == null || !json.has("type")) {
				stats.skipped++;
				stats.parseErrors++;
				return;
			}
			String type = GsonHelper.getAsString(json, "type");
			ResearchRecipeBase recipe;
			if ("ancientwarfare:research_recipe".equals(type)) {
				recipe = parseShaped(key, json, constants, stats);
			} else if ("ancientwarfare:shapeless_research_recipe".equals(type)) {
				recipe = parseShapeless(key, json, constants, stats);
			} else {
				AncientWarfareCore.LOG.info("Skipping non-research recipe {} of type {}", key, type);
				stats.skipped++;
				return;
			}
			if (recipe == null) {
				stats.skipped++;
				return;
			}
			AWCraftingManager.addRecipe(recipe);
			stats.loaded++;
		} catch (Exception e) {
			AncientWarfareCore.LOG.error("Failed parsing research recipe {}", key, e);
			stats.skipped++;
			stats.parseErrors++;
		}
	}

	@Nullable
	private static ResearchRecipeBase parseShaped(ResourceLocation key, JsonObject json, Map<String, Ingredient> constants, LoadStats stats) {
		String research = GsonHelper.getAsString(json, "research");
		if (!ResearchRegistry.researchExists(research)) {
			AncientWarfareCore.LOG.warn("Skipping research recipe {}: missing research goal '{}'", key, research);
			stats.missingResearch++;
			return null;
		}
		ItemStack result = parseResult(json.getAsJsonObject("result"), key, stats);
		if (result.isEmpty()) {
			return null;
		}

		JsonArray patternArray = GsonHelper.getAsJsonArray(json, "pattern");
		List<String> pattern = new ArrayList<>();
		for (JsonElement element : patternArray) {
			pattern.add(GsonHelper.convertToString(element, "pattern entry"));
		}
		pattern = shrink(pattern);
		if (pattern.isEmpty()) {
			AncientWarfareCore.LOG.warn("Skipping research recipe {}: empty pattern", key);
			stats.parseErrors++;
			return null;
		}

		int width = pattern.getFirst().length();
		int height = pattern.size();
		JsonObject keyObj = GsonHelper.getAsJsonObject(json, "key");
		Map<Character, Ingredient> keyMap = new HashMap<>();
		for (Map.Entry<String, JsonElement> entry : keyObj.entrySet()) {
			if (entry.getKey().length() != 1) {
				AncientWarfareCore.LOG.warn("Skipping research recipe {}: invalid key '{}'", key, entry.getKey());
				stats.parseErrors++;
				return null;
			}
			char c = entry.getKey().charAt(0);
			Ingredient ingredient = parseIngredient(entry.getValue(), constants, key);
			if (ingredient == null) {
				stats.parseErrors++;
				return null;
			}
			keyMap.put(c, ingredient);
		}

		NonNullList<Ingredient> inputs = NonNullList.withSize(width * height, Ingredient.EMPTY);
		for (int y = 0; y < height; y++) {
			String row = pattern.get(y);
			if (row.length() != width) {
				AncientWarfareCore.LOG.warn("Skipping research recipe {}: jagged pattern", key);
				stats.parseErrors++;
				return null;
			}
			for (int x = 0; x < width; x++) {
				char c = row.charAt(x);
				if (c == ' ') {
					continue;
				}
				Ingredient ingredient = keyMap.get(c);
				if (ingredient == null) {
					AncientWarfareCore.LOG.warn("Skipping research recipe {}: pattern uses undefined symbol '{}'", key, c);
					stats.parseErrors++;
					return null;
				}
				inputs.set(x + y * width, ingredient);
			}
		}
		return new ShapedResearchRecipe(key, research, result, width, height, inputs);
	}

	@Nullable
	private static ResearchRecipeBase parseShapeless(ResourceLocation key, JsonObject json, Map<String, Ingredient> constants, LoadStats stats) {
		String research = GsonHelper.getAsString(json, "research");
		if (!ResearchRegistry.researchExists(research)) {
			AncientWarfareCore.LOG.warn("Skipping research recipe {}: missing research goal '{}'", key, research);
			stats.missingResearch++;
			return null;
		}
		ItemStack result = parseResult(json.getAsJsonObject("result"), key, stats);
		if (result.isEmpty()) {
			return null;
		}

		NonNullList<Ingredient> ings = NonNullList.create();
		for (JsonElement element : GsonHelper.getAsJsonArray(json, "ingredients")) {
			Ingredient ingredient = parseIngredient(element, constants, key);
			if (ingredient == null) {
				stats.parseErrors++;
				return null;
			}
			ings.add(ingredient);
		}
		if (ings.isEmpty()) {
			AncientWarfareCore.LOG.warn("Skipping research recipe {}: no ingredients", key);
			stats.parseErrors++;
			return null;
		}
		return new ShapelessResearchRecipe(key, research, ings, result);
	}

	private static ItemStack parseResult(JsonObject result, ResourceLocation recipeId, LoadStats stats) {
		String itemId = GsonHelper.getAsString(result, "item");
		Item item = resolveItem(itemId);
		if (item == Items.AIR) {
			AncientWarfareCore.LOG.warn("Skipping research recipe {}: missing result item '{}'", recipeId, itemId);
			stats.missingResult++;
			return ItemStack.EMPTY;
		}
		int count = GsonHelper.getAsInt(result, "count", 1);
		ItemStack stack = new ItemStack(item, Math.max(1, count));
		// AW2 meta/damage on backpack result → BACKPACK_SIZE data component
		if (item == AWCoreItems.BACKPACK.get() && result.has("data")) {
			ItemBackpack.setSizeIndex(stack, GsonHelper.getAsInt(result, "data"));
		}
		return stack;
	}

	@Nullable
	private static Ingredient parseIngredient(JsonElement element, Map<String, Ingredient> constants, @Nullable ResourceLocation recipeId) {
		if (element == null || element.isJsonNull()) {
			return Ingredient.EMPTY;
		}
		if (element.isJsonArray()) {
			List<Ingredient> parts = new ArrayList<>();
			for (JsonElement child : element.getAsJsonArray()) {
				Ingredient part = parseIngredient(child, constants, recipeId);
				if (part == null) {
					return null;
				}
				if (!part.isEmpty()) {
					parts.add(part);
				}
			}
			if (parts.isEmpty()) {
				return Ingredient.EMPTY;
			}
			if (parts.size() == 1) {
				return parts.getFirst();
			}
			return net.neoforged.neoforge.common.crafting.CompoundIngredient.of(parts.toArray(Ingredient[]::new));
		}
		if (!element.isJsonObject()) {
			warn(recipeId, "Invalid ingredient (not an object)");
			return null;
		}
		JsonObject obj = element.getAsJsonObject();
		String type = obj.has("type") ? GsonHelper.getAsString(obj, "type") : "";

		if ("forge:ore_dict".equals(type) || "neoforge:ore_dict".equals(type)) {
			String ore = GsonHelper.getAsString(obj, "ore");
			Ingredient mapped = OreDictMappings.toIngredient(ore);
			if (mapped == null) {
				warn(recipeId, "Unhandled ore_dict '" + ore + "'");
				return null;
			}
			return mapped;
		}
		if ("ancientwarfare:ore_dict_count".equals(type)) {
			String ore = GsonHelper.getAsString(obj, "ore");
			int count = GsonHelper.getAsInt(obj, "count", 1);
			Ingredient mapped = OreDictMappings.toIngredient(ore);
			if (mapped == null) {
				warn(recipeId, "Unhandled ore_dict_count '" + ore + "'");
				return null;
			}
			return CountedIngredient.of(mapped, count);
		}
		if ("ancientwarfare:item_count".equals(type)) {
			String itemId = GsonHelper.getAsString(obj, "item");
			int count = GsonHelper.getAsInt(obj, "count", 1);
			Ingredient base = resolveItemIngredient(itemId, constants, recipeId);
			if (base == null) {
				return null;
			}
			return CountedIngredient.of(base, count);
		}
		if ("minecraft:item_nbt".equals(type) || "forge:nbt".equals(type)) {
			// NBT/components ignored for Stage 1 matching; use base item
			String itemId = GsonHelper.getAsString(obj, "item");
			return resolveItemIngredient(itemId, constants, recipeId);
		}

		if (obj.has("item")) {
			String itemId = GsonHelper.getAsString(obj, "item");
			Ingredient base = resolveItemIngredient(itemId, constants, recipeId);
			if (base == null) {
				return null;
			}
			int count = GsonHelper.getAsInt(obj, "count", 1);
			return CountedIngredient.of(base, count);
		}
		if (obj.has("tag")) {
			ResourceLocation tagId = ResourceLocation.parse(GsonHelper.getAsString(obj, "tag"));
			return Ingredient.of(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, tagId));
		}

		warn(recipeId, "Unsupported ingredient: " + obj);
		return null;
	}

	@Nullable
	private static Ingredient resolveItemIngredient(String itemId, Map<String, Ingredient> constants, @Nullable ResourceLocation recipeId) {
		if (itemId.startsWith("#")) {
			String constName = itemId.substring(1);
			Ingredient constant = constants.get(constName);
			if (constant == null) {
				warn(recipeId, "Unknown constant '" + itemId + "'");
				return null;
			}
			return constant;
		}

		// Legacy meta-item remaps
		if ("minecraft:wool".equals(itemId)) {
			return Ingredient.of(ItemTags.WOOL);
		}
		if ("minecraft:dye".equals(itemId)) {
			return Ingredient.of(net.neoforged.neoforge.common.Tags.Items.DYES);
		}

		Item item = resolveItem(itemId);
		if (item == Items.AIR) {
			warn(recipeId, "Missing item '" + itemId + "'");
			return null;
		}
		return Ingredient.of(item);
	}

	private static Item resolveItem(String itemId) {
		ResourceLocation id = ResourceLocation.tryParse(itemId);
		if (id == null) {
			return Items.AIR;
		}
		return BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR);
	}

	private static void warn(@Nullable ResourceLocation recipeId, String message) {
		if (recipeId == null) {
			AncientWarfareCore.LOG.warn("Research recipe ingredient: {}", message);
		} else {
			AncientWarfareCore.LOG.warn("Research recipe {}: {}", recipeId, message);
		}
	}

	/** Shrink empty borders from a shaped pattern (vanilla/Forge behavior). */
	static List<String> shrink(List<String> pattern) {
		int left = Integer.MAX_VALUE;
		int right = 0;
		int top = 0;
		int bottom = 0;

		for (int row = 0; row < pattern.size(); row++) {
			String s = pattern.get(row);
			int first = firstNonSpace(s);
			int last = lastNonSpace(s);
			left = Math.min(left, first);
			right = Math.max(right, last);
			if (last < 0) {
				if (top == row) {
					top++;
				}
				bottom++;
			} else {
				bottom = 0;
			}
		}

		if (pattern.size() == bottom) {
			return List.of();
		}
		List<String> shrunk = new ArrayList<>(pattern.size() - bottom - top);
		for (int i = 0; i < pattern.size() - bottom - top; i++) {
			String row = pattern.get(i + top);
			if (left > right) {
				shrunk.add("");
			} else {
				shrunk.add(row.substring(left, right + 1));
			}
		}
		return shrunk;
	}

	private static int firstNonSpace(String row) {
		int i = 0;
		while (i < row.length() && row.charAt(i) == ' ') {
			i++;
		}
		return i;
	}

	private static int lastNonSpace(String row) {
		int i = row.length() - 1;
		while (i >= 0 && row.charAt(i) == ' ') {
			i--;
		}
		return i;
	}

	public static final class LoadStats {
		public int loaded;
		public int skipped;
		public int missingResearch;
		public int missingResult;
		public int parseErrors;
		public final Set<String> unresolvedConstants = new HashSet<>();
	}
}
