package com.chrisfull03.ancientwarfare3.automation.tile.torque;

import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationStatics;

public final class TileFlywheelControllerHeavy extends TileFlywheelController {

	@Override
	protected double getEfficiency() {
		return AWAutomationStatics.high_efficiency_factor;
	}

	@Override
	protected double getMaxTransfer() {
		return AWAutomationStatics.high_transfer_max;
	}
}
