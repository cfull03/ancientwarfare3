package com.chrisfull03.ancientwarfare3.automation.item;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.IRotatableBlock;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.IRotatableTile;
import com.chrisfull03.ancientwarfare3.core.interfaces.IBoundedSite;
import com.chrisfull03.ancientwarfare3.core.item.ItemBlockBase;
import com.chrisfull03.ancientwarfare3.core.owner.IOwnable;
import com.chrisfull03.ancientwarfare3.core.util.BlockTools;

public class ItemBlockWorksiteStatic extends ItemBlockBase {

	public ItemBlockWorksiteStatic(Block block) {
		super(block);
	}

	@Override
	public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, IBlockState newState) {
		EnumFacing playerFacing = player.getHorizontalFacing();
		BlockPos pos1 = pos.offset(playerFacing).offset(playerFacing.rotateYCCW(), 2);
		BlockPos pos2 = pos.offset(playerFacing, 4).offset(playerFacing.rotateY(), 4);
		/*
		 * TODO validate that block is not inside work bounds of any other nearby worksites ??
         * TODO validate that worksite does not intersect any others
         */
		boolean val = super.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ, newState);
		if (val) {
			TileEntity worksite = world.getTileEntity(pos);
			if (worksite instanceof IBoundedSite) {
				((IBoundedSite) worksite).setBounds(pos1, pos2);
			}
			if (worksite instanceof IOwnable) {
				((IOwnable) worksite).setOwner(player);
			}
			if (worksite instanceof IRotatableTile) {
				EnumFacing facing = BlockRotationHandler.getFaceForPlacement(player, (IRotatableBlock) block, side);
				((IRotatableTile) worksite).setPrimaryFacing(facing);
			}
			BlockTools.notifyBlockUpdate(world, pos);
		}
		return val;
	}
}
