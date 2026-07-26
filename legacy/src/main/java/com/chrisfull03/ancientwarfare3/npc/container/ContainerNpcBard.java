package com.chrisfull03.ancientwarfare3.npc.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import com.chrisfull03.ancientwarfare3.core.util.SongPlayData;
import com.chrisfull03.ancientwarfare3.npc.entity.NpcBard;

public class ContainerNpcBard extends ContainerNpcBase<NpcBard> {

	public final SongPlayData data;

	public ContainerNpcBard(EntityPlayer player, int x, int y, int z) {
		super(player, x);
		data = entity.getSongs();
	}

	@Override
	public void sendInitData() {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setTag("tuneData", data.writeToNBT(new NBTTagCompound()));
		sendDataToClient(tag);
	}

	@Override
	public void handlePacketData(NBTTagCompound tag) {
		if (tag.hasKey("tuneData")) {
			data.readFromNBT(tag.getCompoundTag("tuneData"));
		}
		refreshGui();
	}

	public void sendTuneDataToServer() {
		if (player.world.isRemote)//handles sending new/updated/changed data back to server on GUI close.  the last GUI to close will be the one whose data 'sticks'
		{
			NBTTagCompound tag = new NBTTagCompound();
			tag.setTag("tuneData", data.writeToNBT(new NBTTagCompound()));
			sendDataToServer(tag);
		}
	}

}
