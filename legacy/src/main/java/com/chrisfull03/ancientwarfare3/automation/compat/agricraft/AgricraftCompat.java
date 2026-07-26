package com.chrisfull03.ancientwarfare3.automation.compat.agricraft;

import com.chrisfull03.ancientwarfare3.automation.registry.CropFarmRegistry;
import com.chrisfull03.ancientwarfare3.core.compat.ICompat;

public class AgricraftCompat implements ICompat {
	@Override
	public String getModId() {
		return "agricraft";
	}

	@Override
	public void init() {
		CropFarmRegistry.registerCrop(new CropAgricraftCrop());
	}
}
