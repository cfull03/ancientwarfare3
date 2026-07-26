package com.chrisfull03.ancientwarfare3.core.manual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ItemElement implements IContentElement {
	private final ItemStack[] itemStacks;

	private ItemElement(ItemStack... itemStacks) {
		this.itemStacks = itemStacks;
	}

	public ItemStack[] getItemStacks() {
		return itemStacks;
	}

	public static IContentElement parse(JsonObject elementJson) {
		if (elementJson.has("items")) {
			List<ItemStack> stacks = new ArrayList<>();
			elementJson.getAsJsonArray("items").forEach(e -> stacks.add(parseStack(e)));
			return new ItemElement(stacks.toArray(new ItemStack[0]));
		}
		return new ItemElement(parseStack(elementJson));
	}

	private static ItemStack parseStack(JsonElement element) {
		if (element.isJsonPrimitive()) {
			return stackOf(element.getAsString(), 1);
		}
		JsonObject obj = element.getAsJsonObject();
		String name = GsonHelper.getAsString(obj, "name");
		int count = GsonHelper.getAsInt(obj, "count", 1);
		return stackOf(name, count);
	}

	private static ItemStack stackOf(String name, int count) {
		Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(name));
		if (item == Items.AIR) {
			return ItemStack.EMPTY;
		}
		return new ItemStack(item, count);
	}
}
