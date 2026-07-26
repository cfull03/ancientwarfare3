package com.chrisfull03.ancientwarfare3.automation.tile.worksite.cropfarm;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import com.chrisfull03.ancientwarfare3.core.util.parsing.BlockStateMatcher;
import com.chrisfull03.ancientwarfare3.core.util.parsing.PropertyStateMatcher;

import java.util.Collections;
import java.util.List;

public class CropMatureDefined extends CropDefault {
	private BlockStateMatcher stateMatcher;
	private PropertyStateMatcher matureStateMatcher;

	public CropMatureDefined(BlockStateMatcher stateMatcher, PropertyStateMatcher matureStateMatcher) {
		this.stateMatcher = stateMatcher;
		this.matureStateMatcher = matureStateMatcher;
	}

	@Override
	public boolean matches(IBlockState state) {
		return stateMatcher.test(state);
	}

	@Override
	public List<BlockPos> getPositionsToHarvest(World world, BlockPos pos, IBlockState state) {
		return matureStateMatcher.test(state) ? Collections.singletonList(pos) : Collections.emptyList();
	}
}
