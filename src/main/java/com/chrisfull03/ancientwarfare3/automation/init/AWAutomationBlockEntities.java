package com.chrisfull03.ancientwarfare3.automation.init;

import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileHandCrankedGenerator;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaftHeavy;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaftLight;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaftMedium;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Automation block-entity registry. AW2 TE ids preserved.
 */
public final class AWAutomationBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AncientWarfareAutomation.MOD_ID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileTorqueShaftLight>> TORQUE_SHAFT_LIGHT_TILE =
			BLOCK_ENTITIES.register("torque_shaft_light_tile", () ->
					BlockEntityType.Builder.of(TileTorqueShaftLight::new, AWAutomationBlocks.TORQUE_SHAFT.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileTorqueShaftMedium>> TORQUE_SHAFT_MEDIUM_TILE =
			BLOCK_ENTITIES.register("torque_shaft_medium_tile", () ->
					BlockEntityType.Builder.of(TileTorqueShaftMedium::new, AWAutomationBlocks.TORQUE_SHAFT.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileTorqueShaftHeavy>> TORQUE_SHAFT_HEAVY_TILE =
			BLOCK_ENTITIES.register("torque_shaft_heavy_tile", () ->
					BlockEntityType.Builder.of(TileTorqueShaftHeavy::new, AWAutomationBlocks.TORQUE_SHAFT.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileHandCrankedGenerator>> HAND_CRANKED_GENERATOR_TILE =
			BLOCK_ENTITIES.register("hand_cranked_generator_tile", () ->
					BlockEntityType.Builder.of(TileHandCrankedGenerator::new, AWAutomationBlocks.HAND_CRANKED_GENERATOR.get()).build(null));

	private AWAutomationBlockEntities() {}
}
