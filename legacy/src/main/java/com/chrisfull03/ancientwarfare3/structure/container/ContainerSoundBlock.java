package com.chrisfull03.ancientwarfare3.structure.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import com.chrisfull03.ancientwarfare3.core.container.ContainerTileBase;
import com.chrisfull03.ancientwarfare3.core.util.BlockTools;
import com.chrisfull03.ancientwarfare3.structure.tile.TileSoundBlock;
import com.chrisfull03.ancientwarfare3.structure.util.BlockSongPlayData;

public class ContainerSoundBlock extends ContainerTileBase<TileSoundBlock> {
	private static final String TUNE_DATA_TAG = "tuneData";
	public BlockSongPlayData data;

	public ContainerSoundBlock(EntityPlayer player, int x, int y, int z) {
		super(player, x, y, z);
		data = tileEntity.getSongs();
	}

	@Override
	public void sendInitData() {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setTag(TUNE_DATA_TAG, data.writeToNBT(new NBTTagCompound()));
		sendDataToClient(tag);
	}

	@Override
	public void handlePacketData(NBTTagCompound tag) {
		if (tag.hasKey(TUNE_DATA_TAG)) {
			tileEntity.getSongs().readFromNBT(tag.getCompoundTag(TUNE_DATA_TAG));
			data = tileEntity.getSongs();
		}
		if (!tileEntity.getWorld().isRemote) {
			tileEntity.resetStateValues();
			tileEntity.markDirty();
			BlockTools.notifyBlockUpdate(tileEntity);
		}
		refreshGui();
	}

	public void sendTuneDataToServer(EntityPlayer player) {
		if (player.world.isRemote)//handles sending new/updated/changed data back to server on GUI close.  the last GUI to close will be the one whose data 'sticks'
		{
			NBTTagCompound tag = new NBTTagCompound();
			tag.setTag(TUNE_DATA_TAG, data.writeToNBT(new NBTTagCompound()));
			sendDataToServer(tag);
		}
	}
}
