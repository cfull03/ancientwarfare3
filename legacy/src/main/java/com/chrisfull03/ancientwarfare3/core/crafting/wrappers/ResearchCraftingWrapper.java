package com.chrisfull03.ancientwarfare3.core.crafting.wrappers;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import com.chrisfull03.ancientwarfare3.core.crafting.ICraftingRecipe;
import com.chrisfull03.ancientwarfare3.core.crafting.RecipeResourceLocation;
import com.chrisfull03.ancientwarfare3.core.crafting.ResearchRecipeBase;
import com.chrisfull03.ancientwarfare3.core.crafting.ShapedResearchRecipe;

import java.util.Optional;

public class ResearchCraftingWrapper implements ICraftingRecipe {
	private static final NonNullList<ItemStack> EMPTY_STACK_LIST = NonNullList.withSize(9, ItemStack.EMPTY);
	private final ResearchRecipeBase recipe;
	private final RecipeResourceLocation registryName;

	public ResearchCraftingWrapper(ResearchRecipeBase researchRecipe) {
		this.recipe = researchRecipe;
		if (researchRecipe.getRegistryName() == null) {
			throw new IllegalArgumentException("Null registryName recipes are not allowed here");
		}
		this.registryName = new RecipeResourceLocation(RecipeResourceLocation.RecipeType.RESEARCH, researchRecipe.getRegistryName());
	}

	@Override
	public boolean isValid() {
		return true;
	}

	@Override
	public NonNullList<Ingredient> getIngredients() {
		return recipe.getIngredients();
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		return recipe.getCraftingResult();
	}

	@Override
	public ItemStack getRecipeOutput() {
		return recipe.getRecipeOutput();
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(InventoryCrafting invCrafting) {
		return EMPTY_STACK_LIST;
	}

	@Override
	public RecipeResourceLocation getRegistryName() {
		return registryName;
	}

	@Override
	public Optional<String> getNeededResearch() {
		return Optional.of(recipe.getNeededResearch());
	}

	@Override
	public int getRecipeWidth() {
		return recipe instanceof ShapedResearchRecipe ? ((ShapedResearchRecipe) recipe).getRecipeWidth() : 3;
	}

	@Override
	public int getRecipeHeight() {
		return recipe instanceof ShapedResearchRecipe ? ((ShapedResearchRecipe) recipe).getRecipeHeight() : 3;
	}
}
