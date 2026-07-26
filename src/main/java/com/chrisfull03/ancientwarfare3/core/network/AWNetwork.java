package com.chrisfull03.ancientwarfare3.core.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class AWNetwork {
	private AWNetwork() {}

	@SubscribeEvent
	public static void register(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(NetworkHandler.CHANNEL_NAME).versioned("1");
		registrar.playToClient(
				PacketResearchInit.TYPE,
				PacketResearchInit.STREAM_CODEC,
				PacketResearchInit::handleClient
		);
		registrar.playToClient(
				PacketResearchUpdate.TYPE,
				PacketResearchUpdate.STREAM_CODEC,
				PacketResearchUpdate::handleClient
		);
		registrar.playToClient(
				PacketResearchStart.TYPE,
				PacketResearchStart.STREAM_CODEC,
				PacketResearchStart::handleClient
		);
		registrar.playBidirectional(
				PacketGui.TYPE,
				PacketGui.STREAM_CODEC,
				PacketGui::handle
		);
		registrar.playToClient(
				PacketManualReload.TYPE,
				PacketManualReload.STREAM_CODEC,
				PacketManualReload::handleClient
		);
		registrar.playToServer(
				PacketItemInteraction.TYPE,
				PacketItemInteraction.STREAM_CODEC,
				PacketItemInteraction::handle
		);
		registrar.playToServer(
				PacketItemMouseScroll.TYPE,
				PacketItemMouseScroll.STREAM_CODEC,
				PacketItemMouseScroll::handle
		);
	}
}
