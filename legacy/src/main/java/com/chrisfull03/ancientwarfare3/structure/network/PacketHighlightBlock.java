package com.chrisfull03.ancientwarfare3.structure.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.network.PacketBase;
import com.chrisfull03.ancientwarfare3.structure.render.BlockHighlightRenderer;
import com.chrisfull03.ancientwarfare3.structure.util.BlockHighlightInfo;

import java.io.IOException;

public class PacketHighlightBlock extends PacketBase {
	private BlockHighlightInfo blockHighlightInfo;

	public PacketHighlightBlock(BlockHighlightInfo blockHighlightInfo) {
		this.blockHighlightInfo = blockHighlightInfo;
	}

	public PacketHighlightBlock() {
	}

	@Override
	protected void writeToStream(ByteBuf data) {
		blockHighlightInfo.serializeToBuffer(data);
	}

	@Override
	protected void readFromStream(ByteBuf data) throws IOException {
		blockHighlightInfo = BlockHighlightInfo.deserializeFromBuffer(data);
	}

	@Override
	@SideOnly(Side.CLIENT)
	protected void execute() {
		BlockHighlightRenderer.setBlockHighlightInfo(blockHighlightInfo);
	}
}
