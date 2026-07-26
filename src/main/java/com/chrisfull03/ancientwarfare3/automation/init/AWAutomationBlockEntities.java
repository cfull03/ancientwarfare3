package com.chrisfull03.ancientwarfare3.automation.init;

import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Automation block-entity registry. Keep AW2 TE ids ({@code quarry_tile}, {@code torque_shaft_light_tile}, …)
 * when registering. Empty skeleton — fill after blocks exist.
 */
public final class AWAutomationBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AncientWarfareAutomation.MOD_ID);

	private AWAutomationBlockEntities() {}
}
