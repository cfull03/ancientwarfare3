package com.chrisfull03.ancientwarfare3.core.crafting.wrappers;

import com.chrisfull03.ancientwarfare3.core.crafting.ICraftingRecipe;
import com.chrisfull03.ancientwarfare3.core.crafting.RecipeResourceLocation;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class RegularCraftingWrapper implements ICraftingRecipe {
	private final RecipeHolder<CraftingRecipe> recipe;
	private final RecipeResourceLocation registryName;

	public RegularCraftingWrapper(RecipeHolder<CraftingRecipe> recipe) {
		this.recipe = recipe;
		registryName = new RecipeResourceLocation(RecipeResourceLocation.RecipeType.REGULAR, recipe.id());
	}

	public RecipeHolder<CraftingRecipe> getRecipeHolder() {
		return recipe;
	}

	@Override
	public boolean isValid() {
		return true;
	}

	@Override
	public NonNullList<Ingredient> getIngredients() {
		return recipe.value().getIngredients();
	}

	@Override
	public ItemStack getCraftingResult(CraftingContainer inv, Level level) {
		if (level == null) {
			return ItemStack.EMPTY;
		}
		return recipe.value().assemble(inv.asCraftInput(), level.registryAccess());
	}

	@Override
	public ItemStack getRecipeOutput(Level level) {
		if (level == null) {
			return ItemStack.EMPTY;
		}
		return recipe.value().getResultItem(level.registryAccess());
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingContainer inv, Level level) {
		return recipe.value().getRemainingItems(inv.asCraftInput());
	}

	@Override
	public RecipeResourceLocation getRegistryName() {
		return registryName;
	}

	@Override
	public Optional<String> getNeededResearch() {
		return Optional.empty();
	}

	@Override
	public int getRecipeWidth() {
		return recipe.value() instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
	}

	@Override
	public int getRecipeHeight() {
		return recipe.value() instanceof ShapedRecipe shaped ? shaped.getHeight() : 3;
	}
}
