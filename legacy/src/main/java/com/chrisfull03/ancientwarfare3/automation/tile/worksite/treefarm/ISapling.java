package com.chrisfull03.ancientwarfare3.automation.tile.worksite.treefarm;

import net.minecraft.item.ItemStack;

public interface ISapling {
	boolean matches(ItemStack stack);

	boolean isRightClick();
}
