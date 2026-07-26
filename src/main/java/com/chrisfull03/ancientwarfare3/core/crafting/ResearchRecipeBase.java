package com.chrisfull03.ancientwarfare3.core.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

public abstract class ResearchRecipeBase {
	private final ResourceLocation registryName;
	private final String neededResearch;
	private final NonNullList<Ingredient> input;
	private final ItemStack output;

	protected ResearchRecipeBase(ResourceLocation registryName, String research, NonNullList<Ingredient> input, ItemStack output) {
		this.registryName = registryName;
		this.neededResearch = research;
		this.input = input;
		this.output = output;
	}

	public ResourceLocation getRegistryName() {
		return registryName;
	}

	public String getNeededResearch() {
		return neededResearch;
	}

	public ItemStack getCraftingResult() {
		return output.copy();
	}

	public ItemStack getRecipeOutput() {
		return output;
	}

	public NonNullList<Ingredient> getIngredients() {
		return input;
	}

	public abstract boolean matches(CraftingContainer inv, Level level);
}
