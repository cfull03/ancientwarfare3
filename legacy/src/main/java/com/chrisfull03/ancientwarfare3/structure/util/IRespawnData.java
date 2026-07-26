package com.chrisfull03.ancientwarfare3.structure.util;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

public interface IRespawnData {
	boolean canRespawn();
	BlockPos getRespawnPos();
	NBTTagCompound getSpawnerSettings();

	long getSpawnTime();
	void setRespawnPos(BlockPos pos);
	void setSpawnerSettings(NBTTagCompound tag);

	void setSpawnTime(long time);
}
