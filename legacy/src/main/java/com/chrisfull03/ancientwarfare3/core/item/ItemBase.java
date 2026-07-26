package com.chrisfull03.ancientwarfare3.core.item;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

public abstract class ItemBase extends Item {
	public ItemBase(String modID, String regName) {
		super();
		setUnlocalizedName(regName);
		setRegistryName(new ResourceLocation(modID, regName));
	}
}
