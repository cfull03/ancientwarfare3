package com.chrisfull03.ancientwarfare3.core.interfaces;

import net.minecraft.nbt.CompoundTag;

public interface IContainerGuiCallback {
	void handlePacketData(CompoundTag data);

	void refreshGui();
}
