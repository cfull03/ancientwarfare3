package com.chrisfull03.ancientwarfare3.core.crafting.wrappers;

import com.chrisfull03.ancientwarfare3.core.crafting.ICraftingRecipe;
import com.chrisfull03.ancientwarfare3.core.crafting.RecipeResourceLocation;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class NoRecipeWrapper implements ICraftingRecipe {
	public static final NoRecipeWrapper INSTANCE = new NoRecipeWrapper();

	private NoRecipeWrapper() {
	}

	@Override
	public boolean isValid() {
		return false;
	}

	@Override
	public NonNullList<Ingredient> getIngredients() {
		return NonNullList.create();
	}

	@Override
	public ItemStack getCraftingResult(CraftingContainer inv, Level level) {
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack getRecipeOutput(Level level) {
		return ItemStack.EMPTY;
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingContainer inv, Level level) {
		return NonNullList.create();
	}

	@Override
	public RecipeResourceLocation getRegistryName() {
		return RecipeResourceLocation.NO_RECIPE_REGISTRY_NAME;
	}

	@Override
	public Optional<String> getNeededResearch() {
		return Optional.empty();
	}

	@Override
	public int getRecipeWidth() {
		return 0;
	}

	@Override
	public int getRecipeHeight() {
		return 0;
	}
}
