package com.chrisfull03.ancientwarfare3.structure.tile;

import net.minecraft.block.state.IBlockState;
import com.chrisfull03.ancientwarfare3.core.tile.IBlockBreakHandler;
import com.chrisfull03.ancientwarfare3.core.util.InventoryTools;

public class TileLootBasket extends TileAdvancedLootChest implements IBlockBreakHandler {
	@Override
	public void onBlockBroken(IBlockState state) {
		InventoryTools.getItemHandlerFrom(this, null).ifPresent(inv -> InventoryTools.dropItemsInWorld(world, inv, pos));
	}
}
