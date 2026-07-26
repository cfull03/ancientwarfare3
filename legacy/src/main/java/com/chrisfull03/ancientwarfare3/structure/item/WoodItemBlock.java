package com.chrisfull03.ancientwarfare3.structure.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import com.chrisfull03.ancientwarfare3.core.item.ItemBlockBase;
import com.chrisfull03.ancientwarfare3.structure.util.WoodVariantHelper;

public class WoodItemBlock extends ItemBlockBase {
	public WoodItemBlock(Block block) {
		super(block);
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		return super.getUnlocalizedName(stack) + "_" + WoodVariantHelper.getVariant(stack).getName();
	}
}
