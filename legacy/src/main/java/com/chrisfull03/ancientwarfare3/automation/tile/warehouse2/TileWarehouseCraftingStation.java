package com.chrisfull03.ancientwarfare3.automation.tile.warehouse2;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import com.chrisfull03.ancientwarfare3.core.interfaces.IInteractableTile;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.core.tile.CraftingRecipeMemory;
import com.chrisfull03.ancientwarfare3.core.tile.IBlockBreakHandler;
import com.chrisfull03.ancientwarfare3.core.tile.TileUpdatable;
import com.chrisfull03.ancientwarfare3.core.util.WorldTools;

import javax.annotation.Nullable;

public class TileWarehouseCraftingStation extends TileUpdatable implements IInteractableTile, IBlockBreakHandler {

	public CraftingRecipeMemory craftingRecipeMemory = new CraftingRecipeMemory(this);

	@Nullable
	public final TileWarehouse getWarehouse() {
		if (pos.getY() <= 1)//could not possibly be a warehouse below...
		{
			return null;
		}
		return WorldTools.getTile(world, pos.down(), TileWarehouse.class).orElse(null);
	}

	@Override
	protected void writeUpdateNBT(NBTTagCompound tag) {
		super.writeUpdateNBT(tag);
		craftingRecipeMemory.writeToNBT(tag);
	}

	@Override
	protected void handleUpdateNBT(NBTTagCompound tag) {
		super.handleUpdateNBT(tag);
		craftingRecipeMemory.readFromNBT(tag);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag) {
		super.readFromNBT(tag);
		craftingRecipeMemory.readFromNBT(tag);
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag) {
		super.writeToNBT(tag);
		craftingRecipeMemory.writeToNBT(tag);
		return tag;
	}

	@Override
	public boolean onBlockClicked(EntityPlayer player, EnumHand hand) {
		if (!player.world.isRemote) {
			NetworkHandler.INSTANCE.openGui(player, NetworkHandler.GUI_WAREHOUSE_CRAFTING, pos);
		}
		return true;
	}

	@Override
	public void onBlockBroken(IBlockState state) {
		craftingRecipeMemory.dropInventory();
	}
}
