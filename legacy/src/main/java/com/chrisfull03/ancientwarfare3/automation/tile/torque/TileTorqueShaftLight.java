package com.chrisfull03.ancientwarfare3.automation.tile.torque;

import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationStatics;

public final class TileTorqueShaftLight extends TileTorqueShaft {

	@Override
	protected double getEfficiency() {
		return AWAutomationStatics.low_efficiency_factor;
	}

	@Override
	protected double getMaxTransfer() {
		return AWAutomationStatics.low_transfer_max;
	}

}
