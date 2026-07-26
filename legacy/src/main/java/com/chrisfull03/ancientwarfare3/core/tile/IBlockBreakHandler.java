package com.chrisfull03.ancientwarfare3.core.tile;

import net.minecraft.block.state.IBlockState;

public interface IBlockBreakHandler {
	void onBlockBroken(IBlockState state);
}
