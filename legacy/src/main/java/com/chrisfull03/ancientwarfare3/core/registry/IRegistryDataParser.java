package com.chrisfull03.ancientwarfare3.core.registry;

import com.google.gson.JsonObject;

public interface IRegistryDataParser {
	String getName();

	void parse(JsonObject json);
}
