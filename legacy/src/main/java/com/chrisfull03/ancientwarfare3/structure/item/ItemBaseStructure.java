package com.chrisfull03.ancientwarfare3.structure.item;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.item.ItemBase;
import com.chrisfull03.ancientwarfare3.core.proxy.IClientRegister;
import com.chrisfull03.ancientwarfare3.core.util.ModelLoaderHelper;
import com.chrisfull03.ancientwarfare3.structure.AncientWarfareStructure;

public class ItemBaseStructure extends ItemBase implements IClientRegister {
	public ItemBaseStructure(String regName) {
		super(AncientWarfareStructure.MOD_ID, regName);
		setCreativeTab(AncientWarfareStructure.TAB);

		AncientWarfareStructure.proxy.addClientRegister(this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerClient() {
		ModelLoaderHelper.registerItem(this, "structure");
	}
}
