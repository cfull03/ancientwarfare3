package com.chrisfull03.ancientwarfare3.core.util;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.structure.AncientWarfareStructure;

import java.io.IOException;

public class PacketHelper {
	private PacketHelper() {}

	public static void writeNBTTag(ByteBuf data, NBTTagCompound tag) {
		try (ByteBufOutputStream outputStream = new ByteBufOutputStream(data)) {
			CompressedStreamTools.writeCompressed(tag, outputStream);
		}
		catch (IOException e) {
			AncientWarfareCore.LOG.error("Error writing tag to buffer:\n", e);
		}
	}

	public static NBTTagCompound readNBTTag(ByteBuf data) {
		try (ByteBufInputStream inputStream = new ByteBufInputStream(data)) {
			return CompressedStreamTools.readCompressed(inputStream);
		}
		catch (IOException e) {
			AncientWarfareStructure.LOG.error("Error reading tag from buffer:\n", e);
			return new NBTTagCompound();
		}
	}
}
