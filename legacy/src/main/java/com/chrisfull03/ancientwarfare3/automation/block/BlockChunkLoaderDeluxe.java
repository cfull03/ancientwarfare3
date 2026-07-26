package com.chrisfull03.ancientwarfare3.automation.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiChunkLoaderDeluxe;
import com.chrisfull03.ancientwarfare3.automation.tile.TileChunkLoaderDeluxe;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;

public class BlockChunkLoaderDeluxe extends BlockChunkLoaderSimple {
	public BlockChunkLoaderDeluxe(String regName) {
		super(regName);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileChunkLoaderDeluxe();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerClient() {
		super.registerClient();

		NetworkHandler.registerGui(NetworkHandler.GUI_CHUNK_LOADER_DELUXE, GuiChunkLoaderDeluxe.class);
	}
}
