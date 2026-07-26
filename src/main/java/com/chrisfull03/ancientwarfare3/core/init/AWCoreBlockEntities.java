package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.tile.TileEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.tile.TileResearchStation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AWCoreBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AncientWarfareCore.MOD_ID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEngineeringStation>> ENGINEERING_STATION =
			BLOCK_ENTITIES.register("engineering_station_tile", () ->
					BlockEntityType.Builder.of(TileEngineeringStation::new, AWCoreBlocks.ENGINEERING_STATION.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileResearchStation>> RESEARCH_STATION =
			BLOCK_ENTITIES.register("research_station_tile", () ->
					BlockEntityType.Builder.of(TileResearchStation::new, AWCoreBlocks.RESEARCH_STATION.get()).build(null));

	private AWCoreBlockEntities() {}
}
