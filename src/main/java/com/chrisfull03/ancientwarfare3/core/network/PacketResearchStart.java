package com.chrisfull03.ancientwarfare3.core.network;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Incremental research start/finish sync (AW2 {@code PacketResearchStart} / PACKET_RESEARCH_START).
 * {@code start=true} begins a goal; {@code start=false} finishes it.
 */
public record PacketResearchStart(String playerName, String toAdd, boolean start) implements CustomPacketPayload {
	public static final Type<PacketResearchStart> TYPE =
			new Type<>(ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, "research_start"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PacketResearchStart> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8,
			PacketResearchStart::playerName,
			ByteBufCodecs.STRING_UTF8,
			PacketResearchStart::toAdd,
			ByteBufCodecs.BOOL,
			PacketResearchStart::start,
			PacketResearchStart::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handleClient(PacketResearchStart packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			var level = context.player().level();
			if (packet.start()) {
				ResearchTracker.INSTANCE.startResearch(level, packet.playerName(), packet.toAdd());
			} else {
				ResearchTracker.INSTANCE.finishResearch(level, packet.playerName(), packet.toAdd());
			}
		});
	}
}
