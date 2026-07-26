package com.chrisfull03.ancientwarfare3.npc.item;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.item.ItemBase;
import com.chrisfull03.ancientwarfare3.core.proxy.IClientRegister;
import com.chrisfull03.ancientwarfare3.core.util.ModelLoaderHelper;
import com.chrisfull03.ancientwarfare3.npc.AncientWarfareNPC;

public abstract class ItemBaseNPC extends ItemBase implements IClientRegister {
	public ItemBaseNPC(String regName) {
		super(AncientWarfareNPC.MOD_ID, regName);
		setCreativeTab(AncientWarfareNPC.TAB);

		AncientWarfareNPC.proxy.addClientRegister(this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerClient() {
		ModelLoaderHelper.registerItem(this, "npc");
	}
}
