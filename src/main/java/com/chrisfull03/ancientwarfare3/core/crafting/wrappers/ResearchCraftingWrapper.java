package com.chrisfull03.ancientwarfare3.core.crafting.wrappers;

import com.chrisfull03.ancientwarfare3.core.crafting.ICraftingRecipe;
import com.chrisfull03.ancientwarfare3.core.crafting.RecipeResourceLocation;
import com.chrisfull03.ancientwarfare3.core.crafting.ResearchRecipeBase;
import com.chrisfull03.ancientwarfare3.core.crafting.ShapedResearchRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class ResearchCraftingWrapper implements ICraftingRecipe {
	private static final NonNullList<ItemStack> EMPTY_STACK_LIST = NonNullList.withSize(9, ItemStack.EMPTY);
	private final ResearchRecipeBase recipe;
	private final RecipeResourceLocation registryName;

	public ResearchCraftingWrapper(ResearchRecipeBase researchRecipe) {
		this.recipe = researchRecipe;
		this.registryName = new RecipeResourceLocation(RecipeResourceLocation.RecipeType.RESEARCH, researchRecipe.getRegistryName());
	}

	public ResearchRecipeBase getResearchRecipe() {
		return recipe;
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
	public ItemStack getCraftingResult(CraftingContainer inv, Level level) {
		return recipe.getCraftingResult();
	}

	@Override
	public ItemStack getRecipeOutput(Level level) {
		return recipe.getRecipeOutput();
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingContainer inv, Level level) {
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
		return recipe instanceof ShapedResearchRecipe shaped ? shaped.getRecipeWidth() : 3;
	}

	@Override
	public int getRecipeHeight() {
		return recipe instanceof ShapedResearchRecipe shaped ? shaped.getRecipeHeight() : 3;
	}
}
