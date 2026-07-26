package com.chrisfull03.ancientwarfare3.core.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

public class ShapedResearchRecipe extends ResearchRecipeBase {
	private final int width;
	private final int height;

	public ShapedResearchRecipe(ResourceLocation registryName, String research, ItemStack output, int width, int height, NonNullList<Ingredient> input) {
		super(registryName, research, input, output);
		this.width = width;
		this.height = height;
	}

	@Override
	public boolean matches(CraftingContainer inv, Level level) {
		int gridWidth = inv.getWidth();
		int gridHeight = inv.getHeight();
		for (int x = 0; x <= gridWidth - width; x++) {
			for (int y = 0; y <= gridHeight - height; y++) {
				if (checkMatch(inv, x, y, false)) {
					return true;
				}
			}
		}
		return false;
	}

	private boolean checkMatch(CraftingContainer inv, int startX, int startY, boolean mirror) {
		int gridWidth = inv.getWidth();
		int gridHeight = inv.getHeight();
		for (int x = 0; x < gridWidth; x++) {
			for (int y = 0; y < gridHeight; y++) {
				int subX = x - startX;
				int subY = y - startY;
				Ingredient target = Ingredient.EMPTY;

				if (subX >= 0 && subY >= 0 && subX < width && subY < height) {
					if (mirror) {
						target = getIngredients().get(width - subX - 1 + subY * width);
					} else {
						target = getIngredients().get(subX + subY * width);
					}
				}

				if (!target.test(inv.getItem(x + y * gridWidth))) {
					return false;
				}
			}
		}
		return true;
	}

	public int getRecipeWidth() {
		return width;
	}

	public int getRecipeHeight() {
		return height;
	}
}
