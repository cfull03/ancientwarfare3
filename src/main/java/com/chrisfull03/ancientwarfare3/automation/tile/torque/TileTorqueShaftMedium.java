package com.chrisfull03.ancientwarfare3.automation.tile.torque;

import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationConfig;
import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class TileTorqueShaftMedium extends TileTorqueShaft {
	public TileTorqueShaftMedium(BlockPos pos, BlockState state) {
		super(AWAutomationBlockEntities.TORQUE_SHAFT_MEDIUM_TILE.get(), pos, state);
	}

	@Override
	protected double getEfficiency() {
		return AWAutomationConfig.MED_EFFICIENCY_FACTOR.get();
	}

	@Override
	protected double getMaxTransfer() {
		return AWAutomationConfig.MED_TRANSFER_MAX.get();
	}
}
