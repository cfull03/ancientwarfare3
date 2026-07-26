package com.chrisfull03.ancientwarfare3.core.research;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Research resource requirement with count (AW2 custom ingredient JSON).
 */
public record ResearchResource(Ingredient ingredient, int count) {
	public static ResearchResource of(Ingredient ingredient, int count) {
		return new ResearchResource(ingredient == null ? Ingredient.EMPTY : ingredient, Math.max(1, count));
	}

	public boolean matches(ItemStack stack) {
		return !stack.isEmpty() && !ingredient.isEmpty() && ingredient.test(stack);
	}

	public ItemStack displayStack() {
		ItemStack[] stacks = ingredient.getItems();
		if (stacks.length == 0) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = stacks[0].copy();
		stack.setCount(count);
		return stack;
	}
}
