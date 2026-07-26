package com.chrisfull03.ancientwarfare3.core.item;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.proxy.IClientRegister;
import com.chrisfull03.ancientwarfare3.core.util.ModelLoaderHelper;

public class ItemBaseCore extends ItemBase implements IClientRegister {
	public ItemBaseCore(String regName) {
		super(AncientWarfareCore.MOD_ID, regName);
		setCreativeTab(AncientWarfareCore.TAB);

		AncientWarfareCore.proxy.addClientRegister(this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerClient() {
		ModelLoaderHelper.registerItem(this, "core");
	}
}
