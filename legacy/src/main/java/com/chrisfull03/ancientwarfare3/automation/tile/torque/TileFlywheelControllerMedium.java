package com.chrisfull03.ancientwarfare3.automation.tile.torque;

import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationStatics;

public final class TileFlywheelControllerMedium extends TileFlywheelController {

	@Override
	protected double getEfficiency() {
		return AWAutomationStatics.med_efficiency_factor;
	}

	@Override
	protected double getMaxTransfer() {
		return AWAutomationStatics.med_transfer_max;
	}
}
