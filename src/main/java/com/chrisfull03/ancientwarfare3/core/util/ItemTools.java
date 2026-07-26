package com.chrisfull03.ancientwarfare3.core.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Minimal item JSON helpers for the info tool (AW2 {@code ItemTools} subset).
 */
public final class ItemTools {
	private ItemTools() {}

	public static JsonElement serializeToJson(ItemStack stack, Level level) {
		JsonObject ret = new JsonObject();
		ret.addProperty("name", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
		if (stack.getCount() > 1) {
			ret.addProperty("count", stack.getCount());
		}
		DataComponentPatch patch = stack.getComponentsPatch();
		if (!patch.isEmpty()) {
			RegistryOps<JsonElement> ops = RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE, level.registryAccess());
			DataComponentPatch.CODEC.encodeStart(ops, patch).result().ifPresent(el -> ret.add("components", el));
		}
		return ret;
	}
}
