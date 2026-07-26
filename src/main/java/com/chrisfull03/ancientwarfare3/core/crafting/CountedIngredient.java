package com.chrisfull03.ancientwarfare3.core.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * Ingredient that also requires a minimum stack size (AW2 IngredientCount / IngredientOreCount).
 */
public final class CountedIngredient implements ICustomIngredient, IIngredientCount {
	public static final MapCodec<CountedIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC.fieldOf("base").forGetter(CountedIngredient::base),
			Codec.INT.fieldOf("count").forGetter(CountedIngredient::count)
	).apply(instance, CountedIngredient::new));

	private final Ingredient base;
	private final int count;

	public CountedIngredient(Ingredient base, int count) {
		this.base = base;
		this.count = Math.max(1, count);
	}

	public Ingredient base() {
		return base;
	}

	public int count() {
		return count;
	}

	public static Ingredient of(Ingredient base, int count) {
		if (count <= 1) {
			return base;
		}
		return new CountedIngredient(base, count).toVanilla();
	}

	@Override
	public boolean test(ItemStack stack) {
		return !stack.isEmpty() && base.test(stack) && stack.getCount() >= count;
	}

	@Override
	public Stream<ItemStack> getItems() {
		return Stream.of(base.getItems()).map(stack -> {
			ItemStack copy = stack.copy();
			copy.setCount(count);
			return copy;
		});
	}

	@Override
	public boolean isSimple() {
		return false;
	}

	@Override
	public IngredientType<?> getType() {
		return AWCoreIngredientTypes.COUNTED.get();
	}

	@Override
	public int getCount() {
		return count;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof CountedIngredient other)) {
			return false;
		}
		return count == other.count && Objects.equals(base, other.base);
	}

	@Override
	public int hashCode() {
		return Objects.hash(base, count);
	}
}
