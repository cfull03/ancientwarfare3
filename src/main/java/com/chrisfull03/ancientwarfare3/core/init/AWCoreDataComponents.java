package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Custom item data components for Ancient Warfare Core.
 */
public final class AWCoreDataComponents {
	public static final DeferredRegister.DataComponents DATA_COMPONENTS =
			DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, AncientWarfareCore.MOD_ID);

	/**
	 * Research goal registry name stored on research notes (AW2 NBT key {@code researchName}).
	 */
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> RESEARCH_NAME =
			DATA_COMPONENTS.registerComponentType(
					"research_name",
					builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

	/**
	 * Hammer work/rotate mode (AW2 NBT key {@code workMode}). {@code true} = work at worksite.
	 */
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> HAMMER_WORK_MODE =
			DATA_COMPONENTS.registerComponentType(
					"hammer_work_mode",
					builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

	/**
	 * Backpack size index 0–3 (AW2 item damage/meta). Slot count = (size + 1) * 9.
	 */
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> BACKPACK_SIZE =
			DATA_COMPONENTS.registerComponentType(
					"backpack_size",
					builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

	/**
	 * Backpack inventory contents (AW2 NBT key {@code backpackItems}).
	 */
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> BACKPACK_ITEMS =
			DATA_COMPONENTS.registerComponentType(
					"backpack_items",
					builder -> builder.persistent(ItemContainerContents.CODEC)
							.networkSynchronized(ItemContainerContents.STREAM_CODEC));

	/**
	 * Info tool dump mode (AW2 NBT key {@code mode}): {@code info}, {@code json}, or {@code loot_entry}.
	 */
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> INFO_TOOL_MODE =
			DATA_COMPONENTS.registerComponentType(
					"info_tool_mode",
					builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

	private AWCoreDataComponents() {}
}
