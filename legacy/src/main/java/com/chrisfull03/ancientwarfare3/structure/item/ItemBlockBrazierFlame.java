package com.chrisfull03.ancientwarfare3.structure.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import com.chrisfull03.ancientwarfare3.core.item.ItemBlockBase;
import com.chrisfull03.ancientwarfare3.structure.block.BlockBrazierFlame;

public class ItemBlockBrazierFlame extends ItemBlockBase {
	public ItemBlockBrazierFlame(Block block) {
		super(block);
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		if (!stack.hasTagCompound()) {
			return super.getUnlocalizedName(stack);
		}

		//noinspection ConstantConditions
		return String.format("%s.%s", super.getUnlocalizedName(stack),
				stack.getTagCompound().getBoolean(BlockBrazierFlame.LIT_TAG) ? "lit" : "unlit");
	}
}
