package com.chrisfull03.ancientwarfare3.structure.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.core.network.PacketGui;
import com.chrisfull03.ancientwarfare3.structure.tile.SpawnerSettings;

public abstract class ContainerSpawnerAdvancedBase extends ContainerBase {

	public SpawnerSettings settings;

	public ContainerSpawnerAdvancedBase(EntityPlayer player) {
		super(player);
	}

	public void sendSettingsToServer() {
		NetworkHandler.sendToServer(getSettingPacket());
	}

	public PacketGui getSettingPacket() {
		NBTTagCompound tag = new NBTTagCompound();
		settings.writeToNBT(tag);

		PacketGui pkt = new PacketGui();
		pkt.setTag("spawnerSettings", tag);
		return pkt;
	}

}
