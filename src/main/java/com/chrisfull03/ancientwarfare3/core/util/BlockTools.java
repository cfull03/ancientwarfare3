package com.chrisfull03.ancientwarfare3.core.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Map;

/**
 * Minimal block JSON helpers for the info tool (AW2 {@code BlockTools#serializeToJson} subset).
 */
public final class BlockTools {
	private BlockTools() {}

	public static JsonElement serializeToJson(BlockState state) {
		JsonObject serializedState = new JsonObject();
		serializedState.addProperty("name", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());

		JsonObject serializedProps = new JsonObject();
		for (Map.Entry<Property<?>, Comparable<?>> prop : state.getValues().entrySet()) {
			serializedProps.addProperty(prop.getKey().getName(), serializeValue(prop.getKey(), prop.getValue()));
		}
		if (!serializedProps.entrySet().isEmpty()) {
			serializedState.add("properties", serializedProps);
		}
		return serializedState;
	}

	@SuppressWarnings("unchecked")
	private static <T extends Comparable<T>> String serializeValue(Property<T> property, Comparable<?> value) {
		return property.getName((T) value);
	}
}
