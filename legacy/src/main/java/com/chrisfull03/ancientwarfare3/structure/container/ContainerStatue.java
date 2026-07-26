package com.chrisfull03.ancientwarfare3.structure.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.core.util.WorldTools;
import com.chrisfull03.ancientwarfare3.structure.tile.EntityStatueInfo;
import com.chrisfull03.ancientwarfare3.structure.tile.TileStatue;

import java.util.Optional;

public class ContainerStatue extends ContainerBase {
	private TileStatue statue;
	public ContainerStatue(EntityPlayer player, int x, int y, int z) {
		super(player);
		Optional<TileStatue> te = WorldTools.getTile(player.world, new BlockPos(x, y, z), TileStatue.class);
		if (!te.isPresent()) {
			throw new IllegalArgumentException("Statue not found");
		}
		statue = te.get();
	}

	public EntityStatueInfo getStatueInfo() {
		return statue.getEntityStatueInfo();
	}

	@Override
	public void handlePacketData(NBTTagCompound tag) {
		statue.getEntityStatueInfo().deserializeNBT(tag);
		statue.markDirty();
	}

	public void updateServer() {
		sendDataToServer(statue.getEntityStatueInfo().serializeNBT(new NBTTagCompound()));
	}
}
