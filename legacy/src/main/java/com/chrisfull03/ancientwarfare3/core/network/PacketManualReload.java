package com.chrisfull03.ancientwarfare3.core.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.manual.ManualContentRegistry;
import com.chrisfull03.ancientwarfare3.core.registry.RegistryLoader;

import java.io.IOException;

public class PacketManualReload extends PacketBase {
	@Override
	protected void writeToStream(ByteBuf data) {
		//noop
	}

	@Override
	protected void readFromStream(ByteBuf data) throws IOException {
		//noop
	}

	@Override
	@SideOnly(Side.CLIENT)
	protected void execute() {
		ManualContentRegistry.clearContents();
		RegistryLoader.reload("manual_content");
		Minecraft.getMinecraft().player.sendMessage(new TextComponentString("Manual content reloaded"));
	}
}
