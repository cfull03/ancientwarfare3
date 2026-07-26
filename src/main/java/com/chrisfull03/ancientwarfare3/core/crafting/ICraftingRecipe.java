package com.chrisfull03.ancientwarfare3.core.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import java.util.Optional;

public interface ICraftingRecipe {
	boolean isValid();

	NonNullList<Ingredient> getIngredients();

	ItemStack getCraftingResult(CraftingContainer inv, Level level);

	ItemStack getRecipeOutput(Level level);

	NonNullList<ItemStack> getRemainingItems(CraftingContainer inv, Level level);

	RecipeResourceLocation getRegistryName();

	Optional<String> getNeededResearch();

	int getRecipeWidth();

	int getRecipeHeight();
}
