package com.chrisfull03.ancientwarfare3.structure.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;

public class ContainerStructureSelectionBase extends ContainerBase {

	public String structureName;

	public ContainerStructureSelectionBase(EntityPlayer player) {
		super(player);
	}

	public void handleNameSelection(String name) {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setString("structName", name);
		sendDataToServer(tag);
	}

}
