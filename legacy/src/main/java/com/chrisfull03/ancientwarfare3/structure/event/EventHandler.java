package com.chrisfull03.ancientwarfare3.structure.event;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.ChunkWatchEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.chrisfull03.ancientwarfare3.core.gamedata.AWGameData;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.structure.gamedata.StructureMap;
import com.chrisfull03.ancientwarfare3.structure.network.PacketStructureEntry;

public class EventHandler {
	private EventHandler() {}

	public static final EventHandler INSTANCE = new EventHandler();

	@SubscribeEvent
	public void onChunkWatch(ChunkWatchEvent.Watch evt) {
		if (evt.getChunkInstance() == null) {
			return;
		}
		Chunk chunk = evt.getChunkInstance();
		EntityPlayerMP player = evt.getPlayer();

		AWGameData.INSTANCE.getPerWorldData(player.world, StructureMap.class).getStructureAt(player.world, chunk.x, chunk.z)
				.ifPresent(structureEntry -> NetworkHandler.sendToPlayer(player,
						new PacketStructureEntry(player.world.provider.getDimension(), chunk.x, chunk.z, structureEntry)
				));
	}
}
