package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.block.BlockEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.block.BlockResearchStation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AWCoreBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AncientWarfareCore.MOD_ID);

	public static final DeferredBlock<Block> ENGINEERING_STATION =
			BLOCKS.register("engineering_station", BlockEngineeringStation::new);
	public static final DeferredBlock<Block> RESEARCH_STATION =
			BLOCKS.register("research_station", BlockResearchStation::new);

	public static final DeferredItem<BlockItem> ENGINEERING_STATION_ITEM =
			AWCoreItems.ITEMS.registerSimpleBlockItem(ENGINEERING_STATION);
	public static final DeferredItem<BlockItem> RESEARCH_STATION_ITEM =
			AWCoreItems.ITEMS.registerSimpleBlockItem(RESEARCH_STATION);

	private AWCoreBlocks() {}
}
