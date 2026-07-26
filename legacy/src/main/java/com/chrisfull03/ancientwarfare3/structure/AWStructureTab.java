package com.chrisfull03.ancientwarfare3.structure;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import com.chrisfull03.ancientwarfare3.structure.init.AWStructureItems;

public class AWStructureTab extends CreativeTabs {
	public AWStructureTab() {
		super("tabs.structures");
	}

	@Override
	public ItemStack getTabIconItem() {
		return new ItemStack(AWStructureItems.STRUCTURE_SCANNER);
	}
}
