package com.chrisfull03.ancientwarfare3.core;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreItems;

public class AWCoreTab extends CreativeTabs {
	public AWCoreTab() {
		super("tabs.awcore");
	}

	@Override
	public ItemStack getTabIconItem() {
		return new ItemStack(AWCoreItems.RESEARCH_BOOK);
	}
}
