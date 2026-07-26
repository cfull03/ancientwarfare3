package com.chrisfull03.ancientwarfare3.core.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShapelessResearchRecipe extends ResearchRecipeBase {
	public ShapelessResearchRecipe(ResourceLocation registryName, String research, NonNullList<Ingredient> ings, ItemStack result) {
		super(registryName, research, ings, result);
	}

	@Override
	public boolean matches(CraftingContainer inv, Level level) {
		NonNullList<Ingredient> ingredients = getIngredients();
		List<Boolean> ingredientsMatched = new ArrayList<>(Collections.nCopies(ingredients.size(), false));

		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack itemstack = inv.getItem(i);
			if (itemstack.isEmpty()) {
				continue;
			}
			boolean matched = false;
			for (int j = 0; j < ingredients.size(); j++) {
				if (!ingredientsMatched.get(j) && ingredients.get(j).test(itemstack)) {
					ingredientsMatched.set(j, true);
					matched = true;
					break;
				}
			}
			if (!matched) {
				return false;
			}
		}

		return !ingredientsMatched.contains(false);
	}
}
