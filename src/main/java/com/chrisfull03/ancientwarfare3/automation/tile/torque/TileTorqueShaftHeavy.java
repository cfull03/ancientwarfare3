package com.chrisfull03.ancientwarfare3.automation.tile.torque;

import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationConfig;
import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class TileTorqueShaftHeavy extends TileTorqueShaft {
	public TileTorqueShaftHeavy(BlockPos pos, BlockState state) {
		super(AWAutomationBlockEntities.TORQUE_SHAFT_HEAVY_TILE.get(), pos, state);
	}

	@Override
	protected double getEfficiency() {
		return AWAutomationConfig.HIGH_EFFICIENCY_FACTOR.get();
	}

	@Override
	protected double getMaxTransfer() {
		return AWAutomationConfig.HIGH_TRANSFER_MAX.get();
	}
}
