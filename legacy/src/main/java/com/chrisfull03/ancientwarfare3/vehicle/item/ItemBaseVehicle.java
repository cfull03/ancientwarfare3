package com.chrisfull03.ancientwarfare3.vehicle.item;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.item.ItemBase;
import com.chrisfull03.ancientwarfare3.core.proxy.IClientRegister;
import com.chrisfull03.ancientwarfare3.core.util.ModelLoaderHelper;
import com.chrisfull03.ancientwarfare3.npc.AncientWarfareNPC;
import com.chrisfull03.ancientwarfare3.vehicle.AncientWarfareVehicles;

public abstract class ItemBaseVehicle extends ItemBase implements IClientRegister {
	public ItemBaseVehicle(String regName) {
		super(AncientWarfareVehicles.MOD_ID, regName);
		setCreativeTab(AncientWarfareVehicles.TAB);

		AncientWarfareNPC.proxy.addClientRegister(this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerClient() {
		ModelLoaderHelper.registerItem(this, "vehicle");
	}
}
