package com.chrisfull03.ancientwarfare3.core.crafting;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class AWCoreIngredientTypes {
	public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES =
			DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, AncientWarfareCore.MOD_ID);

	public static final DeferredHolder<IngredientType<?>, IngredientType<CountedIngredient>> COUNTED =
			INGREDIENT_TYPES.register("counted", () -> new IngredientType<>(CountedIngredient.CODEC));

	private AWCoreIngredientTypes() {
	}
}
