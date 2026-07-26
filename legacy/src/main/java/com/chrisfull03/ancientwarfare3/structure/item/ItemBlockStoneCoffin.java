package com.chrisfull03.ancientwarfare3.structure.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import com.chrisfull03.ancientwarfare3.core.util.NBTBuilder;
import com.chrisfull03.ancientwarfare3.structure.block.BlockCoffin;
import com.chrisfull03.ancientwarfare3.structure.block.BlockStoneCoffin;
import com.chrisfull03.ancientwarfare3.structure.init.AWStructureBlocks;

@SuppressWarnings("squid:MaximumInheritanceDepth")
public class ItemBlockStoneCoffin extends ItemBlockCoffin {
	private static final String VARIANT_TAG = "variant";

	public ItemBlockStoneCoffin(Block block) {
		super(block);
	}

	@Override
	protected boolean mayPlace(World world, BlockPos pos, EnumFacing sidePlacedOn, EntityPlayer placer) {
		return canPlace(world, pos, sidePlacedOn, placer);
	}

	public static boolean canPlace(World world, BlockPos pos, EnumFacing sidePlacedOn, EntityPlayer placer) {
		EnumFacing facing = placer.getHorizontalFacing();
		for (int offset = 1; offset < 4; offset++) {
			if (!mayPlaceAt(world, pos.offset(facing, offset), sidePlacedOn, false)) {
				return false;
			}
			if (!mayPlaceAt(world, pos.offset(facing.rotateYCCW(), 1).offset(facing, offset), sidePlacedOn, false)) {
				return false;
			}
		}
		return true;
	}

	public static BlockStoneCoffin.Variant getVariant(ItemStack stack) {
		//noinspection ConstantConditions
		return stack.hasTagCompound() ? BlockStoneCoffin.Variant.fromName(stack.getTagCompound().getString(VARIANT_TAG)) : BlockStoneCoffin.Variant.getDefault();
	}

	public static ItemStack getVariantStack(BlockCoffin.IVariant variant) {
		ItemStack stack = new ItemStack(AWStructureBlocks.STONE_COFFIN);
		stack.setTagCompound(new NBTBuilder().setString(VARIANT_TAG, variant.getName()).build());
		return stack;
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		if (!stack.hasTagCompound()) {
			return super.getUnlocalizedName(stack);
		}

		//noinspection ConstantConditions
		return String.format("%s.%s", super.getUnlocalizedName(stack), stack.getTagCompound().getString(VARIANT_TAG));
	}
}
