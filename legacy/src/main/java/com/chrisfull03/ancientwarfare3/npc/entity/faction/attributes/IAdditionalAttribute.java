package com.chrisfull03.ancientwarfare3.npc.entity.faction.attributes;

import java.util.Optional;

public interface IAdditionalAttribute<T> {
	String getName();

	Class<T> getValueClass();

	Optional<T> parseValue(String value);
}
