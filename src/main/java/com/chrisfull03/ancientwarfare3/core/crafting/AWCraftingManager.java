package com.chrisfull03.ancientwarfare3.core.crafting;

import com.chrisfull03.ancientwarfare3.core.config.AWCoreConfig;
import com.chrisfull03.ancientwarfare3.core.crafting.wrappers.NoRecipeWrapper;
import com.chrisfull03.ancientwarfare3.core.crafting.wrappers.RegularCraftingWrapper;
import com.chrisfull03.ancientwarfare3.core.crafting.wrappers.ResearchCraftingWrapper;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import com.chrisfull03.ancientwarfare3.core.util.InventoryTools;
import com.chrisfull03.ancientwarfare3.core.util.TriFunction;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public final class AWCraftingManager {
	private static final Map<ResourceLocation, ResearchRecipeBase> RESEARCH_RECIPES = new LinkedHashMap<>();

	private static final AbstractContainerMenu DUMMY_MENU = new AbstractContainerMenu(null, -1) {
		@Override
		public ItemStack quickMoveStack(Player player, int index) {
			return ItemStack.EMPTY;
		}

		@Override
		public boolean stillValid(Player player) {
			return true;
		}

		@Override
		public void slotsChanged(net.minecraft.world.Container container) {
		}
	};

	private AWCraftingManager() {
	}

	static void addRecipe(ResearchRecipeBase recipe) {
		RESEARCH_RECIPES.put(recipe.getRegistryName(), recipe);
	}

	public static void clearResearchRecipes() {
		RESEARCH_RECIPES.clear();
	}

	public static Collection<ResearchRecipeBase> getRecipes() {
		return Collections.unmodifiableCollection(RESEARCH_RECIPES.values());
	}

	@Nullable
	public static ResearchRecipeBase getResearchRecipe(ResourceLocation id) {
		return RESEARCH_RECIPES.get(id);
	}

	private static List<ICraftingRecipe> findMatchingResearchRecipes(CraftingContainer inventory, Level world, String playerName) {
		List<ICraftingRecipe> ret = new ArrayList<>();
		if (world == null) {
			return ret;
		}
		for (ResearchRecipeBase recipe : RESEARCH_RECIPES.values()) {
			if (recipe.matches(inventory, world) && canPlayerCraft(recipe, world, playerName)) {
				ret.add(new ResearchCraftingWrapper(recipe));
			}
		}
		return ret;
	}

	private static boolean canPlayerCraft(ResearchRecipeBase recipe, Level world, String playerName) {
		if (!AWCoreConfig.USE_RESEARCH_SYSTEM.get()) {
			return true;
		}
		if (playerName == null || playerName.isEmpty()) {
			return true;
		}
		return ResearchTracker.INSTANCE.hasPlayerCompleted(world, playerName, recipe.getNeededResearch());
	}

	private static List<ICraftingRecipe> findMatchingRegularRecipes(CraftingContainer inventory, @Nullable Level world) {
		List<ICraftingRecipe> ret = new ArrayList<>();
		if (world == null) {
			return ret;
		}
		for (RecipeHolder<CraftingRecipe> recipe : world.getRecipeManager().getRecipesFor(RecipeType.CRAFTING, inventory.asCraftInput(), world)) {
			ret.add(new RegularCraftingWrapper(recipe));
		}
		return ret;
	}

	public static List<ICraftingRecipe> findMatchingRecipes(CraftingContainer inventory, Level world, @Nullable String playerName) {
		List<ICraftingRecipe> recipes = findMatchingResearchRecipes(inventory, world, playerName == null ? "" : playerName);
		recipes.addAll(findMatchingRegularRecipes(inventory, world));
		return recipes;
	}

	@SuppressWarnings("unchecked")
	public static ICraftingRecipe getRecipe(RecipeResourceLocation recipe, @Nullable Level level) {
		if (level == null) {
			return NoRecipeWrapper.INSTANCE;
		}
		return switch (recipe.getRecipeType()) {
			case REGULAR -> {
				Optional<RecipeHolder<?>> opt = level.getRecipeManager().byKey(recipe.getResourceLocation());
				if (opt.isPresent() && opt.get().value() instanceof CraftingRecipe) {
					yield new RegularCraftingWrapper((RecipeHolder<CraftingRecipe>) (RecipeHolder<?>) opt.get());
				}
				yield NoRecipeWrapper.INSTANCE;
			}
			case RESEARCH -> {
				ResearchRecipeBase resRecipe = RESEARCH_RECIPES.get(recipe.getResourceLocation());
				yield resRecipe != null ? new ResearchCraftingWrapper(resRecipe) : NoRecipeWrapper.INSTANCE;
			}
			default -> NoRecipeWrapper.INSTANCE;
		};
	}

	public static TransientCraftingContainer fillCraftingMatrixFromInventory(List<ItemStack> resources) {
		TransientCraftingContainer invCrafting = new TransientCraftingContainer(DUMMY_MENU, 3, 3);
		for (int i = 0; i < resources.size() && i < invCrafting.getContainerSize(); i++) {
			invCrafting.setItem(i, resources.get(i));
		}
		return invCrafting;
	}

	public static NonNullList<ItemStack> getRecipeInventoryMatch(ICraftingRecipe recipe, IItemHandler inventory) {
		return getRecipeInventoryMatch(recipe, NonNullList.create(), inventory);
	}

	public static NonNullList<ItemStack> getRecipeInventoryMatch(ICraftingRecipe recipe, List<ItemStack> exactStacks, IItemHandler inventory) {
		return getRecipeInventoryMatch(recipe, exactStacks, s -> InventoryTools.hasCountOrMore(inventory, s), inventory);
	}

	public static NonNullList<ItemStack> getRecipeInventoryMatch(ICraftingRecipe recipe, List<ItemStack> exactStacks, Function<ItemStack, Boolean> hasCountOrMore, IItemHandler inventory) {
		return getRecipeInventoryMatch(recipe, exactStacks, hasCountOrMore, inventory, () -> NonNullList.withSize(9, ItemStack.EMPTY), (list, slot, stack) -> {
			list.set(slot, stack);
			return list;
		}, (a, in) -> NonNullList.create());
	}

	public static <T> T getRecipeInventoryMatch(ICraftingRecipe recipe, IItemHandler inventory, Supplier<T> initialize, TriConsumer<T, Integer, ItemStack> onMatch, BiConsumer<T, Ingredient> onFail) {
		return getRecipeInventoryMatch(recipe, NonNullList.create(), s -> InventoryTools.hasCountOrMore(inventory, s), inventory, initialize, onMatch, onFail);
	}

	public static <T> T getRecipeInventoryMatch(ICraftingRecipe recipe, List<ItemStack> exactStacks, Function<ItemStack, Boolean> hasCountOrMore, IItemHandler inventory, Supplier<T> initialize, TriConsumer<T, Integer, ItemStack> onMatch, BiConsumer<T, Ingredient> onFail) {
		return getRecipeInventoryMatch(recipe, exactStacks, hasCountOrMore, inventory, initialize, (t, i, s) -> {
			onMatch.accept(t, i, s);
			return t;
		}, (t, in) -> {
			onFail.accept(t, in);
			return t;
		});
	}

	private static <T> T getRecipeInventoryMatch(ICraftingRecipe recipe, List<ItemStack> exactStacks, Function<ItemStack, Boolean> hasCountOrMore, IItemHandler inventory, Supplier<T> initialize, TriFunction<T, Integer, ItemStack, T> onMatch, BiFunction<T, Ingredient, T> onFail) {
		T ret = initialize.get();

		if (!recipe.isValid()) {
			ret = onFail.apply(ret, Ingredient.EMPTY);
			return ret;
		}

		Map<Integer, IngredientMatchData> ingredientsData = getIngredientData(recipe.getIngredients());
		Map<Integer, Ingredient> remainingIngredients = getSlotIngredients(ingredientsData);

		ret = matchExactStacks(exactStacks, hasCountOrMore, onMatch, ret, ingredientsData, remainingIngredients);

		if (remainingIngredients.isEmpty()) {
			return ret;
		}

		ret = matchUsingRecipeIngredients(inventory, onMatch, ret, ingredientsData, remainingIngredients);
		ret = processFailedIngredients(onFail, ret, remainingIngredients);
		return ret;
	}

	private static <T> T matchUsingRecipeIngredients(IItemHandler inventory, TriFunction<T, Integer, ItemStack, T> onMatch, T ret, Map<Integer, IngredientMatchData> ingredientsData, Map<Integer, Ingredient> remainingIngredients) {
		for (int slot = 0; slot < inventory.getSlots() && !remainingIngredients.isEmpty(); slot++) {
			ItemStack resourceStack = inventory.getStackInSlot(slot);
			if (resourceStack.isEmpty()) {
				continue;
			}
			ret = matchIngredientsToStack(onMatch, ret, ingredientsData, remainingIngredients, resourceStack);
		}
		return ret;
	}

	private static <T> T matchIngredientsToStack(TriFunction<T, Integer, ItemStack, T> onMatch, T ret, Map<Integer, IngredientMatchData> ingredientsData, Map<Integer, Ingredient> remainingIngredients, ItemStack resourceStack) {
		int currentStackCount = resourceStack.getCount();

		Iterator<Map.Entry<Integer, Ingredient>> it = remainingIngredients.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<Integer, Ingredient> entry = it.next();
			Ingredient ingredient = entry.getValue();

			if (ingredient.test(resourceStack)) {
				IngredientMatchData ingredientData = ingredientsData.get(entry.getKey());
				int countToRemove = Math.min(ingredientData.remainingCount, currentStackCount);
				currentStackCount -= countToRemove;
				ingredientData.remainingCount -= countToRemove;
				if (ingredientData.remainingCount < 1) {
					ret = addSuccessfulMatch(ret, onMatch, resourceStack, ingredientData.count, ingredientData.index);
					it.remove();
				}
				if (currentStackCount <= 0) {
					break;
				}
			}
		}
		return ret;
	}

	private static <T> T matchExactStacks(List<ItemStack> exactStacks, Function<ItemStack, Boolean> hasCountOrMore, TriFunction<T, Integer, ItemStack, T> onMatch, T ret, Map<Integer, IngredientMatchData> ingredientsData, Map<Integer, Ingredient> remainingIngredients) {
		Map<ItemStack, Set<Integer>> consolidatedStacks = consolidateStacks(exactStacks, ingredientsData);
		for (Map.Entry<ItemStack, Set<Integer>> consolidatedStack : consolidatedStacks.entrySet()) {
			ItemStack stack = consolidatedStack.getKey();
			if (hasCountOrMore.apply(stack)) {
				for (Integer ingredientIndex : consolidatedStack.getValue()) {
					remainingIngredients.remove(ingredientIndex);
					if (ingredientsData.containsKey(ingredientIndex)) {
						IngredientMatchData ingredientData = ingredientsData.get(ingredientIndex);
						ret = addSuccessfulMatch(ret, onMatch, stack, ingredientData.count, ingredientData.index);
					} else {
						ret = addSuccessfulMatch(ret, onMatch, stack, 1, ingredientIndex);
					}
				}
			} else {
				for (int ingredientIndex : consolidatedStack.getValue()) {
					if (!remainingIngredients.containsKey(ingredientIndex)) {
						Ingredient ingredient = Ingredient.of(consolidatedStack.getKey());
						remainingIngredients.put(ingredientIndex, ingredient);
						ingredientsData.put(ingredientIndex, getSlotIngredient(ingredientIndex, ingredient));
					}
				}
			}
		}
		return ret;
	}

	private static <T> T addSuccessfulMatch(T ret, TriFunction<T, Integer, ItemStack, T> onMatch, ItemStack resourceStack, int count, int index) {
		ItemStack stackFound = resourceStack.copy();
		stackFound.setCount(count);
		return onMatch.apply(ret, index, stackFound);
	}

	private static Map<ItemStack, Set<Integer>> consolidateStacks(List<ItemStack> exactStacks, Map<Integer, IngredientMatchData> ingredientsData) {
		Map<ItemStack, Set<Integer>> ret = new HashMap<>();
		Set<Integer> matchedIngredientIndexes = new HashSet<>();
		int slot = 0;
		for (ItemStack stack : exactStacks) {
			consolidateStack(ingredientsData, ret, matchedIngredientIndexes, stack, slot);
			slot++;
		}
		return ret;
	}

	private static void consolidateStack(Map<Integer, IngredientMatchData> ingredientsData, Map<ItemStack, Set<Integer>> stackIngredientIndexes,
			Set<Integer> matchedIngredientIndexes, ItemStack stack, int slot) {
		if (stack.isEmpty()) {
			return;
		}
		int index = getIngredientIndexForStack(ingredientsData, matchedIngredientIndexes, stack);
		int count = 1;
		if (index == -1) {
			index = slot;
		} else {
			count = ingredientsData.get(index).count;
		}
		matchedIngredientIndexes.add(index);
		Optional<Map.Entry<ItemStack, Set<Integer>>> matching = getMatchingStackEntry(stackIngredientIndexes, stack);
		if (matching.isPresent()) {
			Map.Entry<ItemStack, Set<Integer>> entry = matching.get();
			entry.getKey().grow(count);
			entry.getValue().add(index);
		} else {
			Set<Integer> indexes = new HashSet<>();
			indexes.add(index);
			ItemStack stackCopy = stack.copy();
			stackCopy.setCount(count);
			stackIngredientIndexes.put(stackCopy, indexes);
		}
	}

	private static int getIngredientIndexForStack(Map<Integer, IngredientMatchData> ingredientsData, Set<Integer> matchedIngredientIndexes, ItemStack stack) {
		for (Map.Entry<Integer, IngredientMatchData> ingredientData : ingredientsData.entrySet()) {
			IngredientMatchData data = ingredientData.getValue();
			if (!matchedIngredientIndexes.contains(data.index) && data.ingredient.test(stack)) {
				return data.index;
			}
		}
		return -1;
	}

	private static Optional<Map.Entry<ItemStack, Set<Integer>>> getMatchingStackEntry(Map<ItemStack, Set<Integer>> stacks, ItemStack stackToFind) {
		for (Map.Entry<ItemStack, Set<Integer>> entry : stacks.entrySet()) {
			if (InventoryTools.doItemStacksMatch(entry.getKey(), stackToFind)) {
				return Optional.of(entry);
			}
		}
		return Optional.empty();
	}

	private static Map<Integer, Ingredient> getSlotIngredients(Map<Integer, IngredientMatchData> ingredientsData) {
		Map<Integer, Ingredient> ret = new HashMap<>();
		ingredientsData.forEach((slot, ingredientData) -> ret.put(slot, ingredientData.ingredient));
		return ret;
	}

	private static <T> T processFailedIngredients(BiFunction<T, Ingredient, T> onFail, T ret, Map<Integer, Ingredient> remainingIngredients) {
		for (Ingredient ingredient : remainingIngredients.values()) {
			ret = onFail.apply(ret, ingredient);
		}
		return ret;
	}

	private static class IngredientMatchData {
		public Ingredient ingredient;
		public int index;
		public int count;
		public int remainingCount;

		private IngredientMatchData(Ingredient ingredient, int index, int count) {
			this.ingredient = ingredient;
			this.index = index;
			this.count = count;
			remainingCount = count;
		}
	}

	private static Map<Integer, IngredientMatchData> getIngredientData(NonNullList<Ingredient> ingredients) {
		Map<Integer, IngredientMatchData> ret = new LinkedHashMap<>();
		for (int slot = 0; slot < ingredients.size(); slot++) {
			Ingredient ingredient = ingredients.get(slot);
			if (ingredient.isEmpty()) {
				continue;
			}
			ret.put(slot, getSlotIngredient(slot, ingredient));
		}
		return ret;
	}

	private static IngredientMatchData getSlotIngredient(int slot, Ingredient ingredient) {
		int count = ingredient.getCustomIngredient() instanceof IIngredientCount counted ? counted.getCount() : 1;
		return new IngredientMatchData(ingredient, slot, count);
	}

	public static NonNullList<ItemStack> getReusableStacks(ICraftingRecipe recipe, CraftingContainer craftMatrix, Level level) {
		return recipe.getRemainingItems(craftMatrix, level).stream()
				.filter(s -> !s.isEmpty() && recipe.getIngredients().stream().anyMatch(i -> i.test(s)))
				.collect(Collectors.toCollection(NonNullList::create));
	}

	@FunctionalInterface
	public interface TriConsumer<A, B, C> {
		void accept(A a, B b, C c);
	}
}
