package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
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

	private AWCoreDataComponents() {}
}
