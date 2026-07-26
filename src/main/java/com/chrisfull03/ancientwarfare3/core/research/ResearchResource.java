package com.chrisfull03.ancientwarfare3.core.research;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

/**
 * Lightweight research resource requirement (ports AW2 custom ingredient JSON).
 */
public record ResearchResource(Optional<Item> item, Optional<TagKey<Item>> tag, int count) {
	public static ResearchResource ofItem(ResourceLocation id, int count) {
		Item item = BuiltInRegistries.ITEM.get(id);
		return new ResearchResource(Optional.of(item), Optional.empty(), count);
	}

	public static ResearchResource ofTag(TagKey<Item> tag, int count) {
		return new ResearchResource(Optional.empty(), Optional.of(tag), count);
	}

	public Ingredient asIngredient() {
		if (item.isPresent()) {
			return Ingredient.of(new ItemStack(item.get(), Math.max(1, count)));
		}
		return tag.map(Ingredient::of).orElse(Ingredient.EMPTY);
	}

	public boolean matches(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		if (item.isPresent()) {
			return stack.is(item.get());
		}
		return tag.map(stack::is).orElse(false);
	}
}
