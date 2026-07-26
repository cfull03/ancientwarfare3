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
 * Incremental research sync (AW2 {@code PacketResearchUpdate} / PACKET_RESEARCH_ADD).
 * <ul>
 *   <li>{@code live=true, add=true} — completed research added</li>
 *   <li>{@code live=false, add=true/false} — queued goal add/remove</li>
 * </ul>
 */
public record PacketResearchUpdate(String playerName, String toAdd, boolean add, boolean live)
		implements CustomPacketPayload {
	public static final Type<PacketResearchUpdate> TYPE =
			new Type<>(ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, "research_update"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PacketResearchUpdate> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8,
			PacketResearchUpdate::playerName,
			ByteBufCodecs.STRING_UTF8,
			PacketResearchUpdate::toAdd,
			ByteBufCodecs.BOOL,
			PacketResearchUpdate::add,
			ByteBufCodecs.BOOL,
			PacketResearchUpdate::live,
			PacketResearchUpdate::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handleClient(PacketResearchUpdate packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			var level = context.player().level();
			if (packet.live()) {
				if (packet.add()) {
					ResearchTracker.INSTANCE.addResearch(level, packet.playerName(), packet.toAdd());
				}
			} else if (packet.add()) {
				ResearchTracker.INSTANCE.addQueuedGoal(level, packet.playerName(), packet.toAdd());
			} else {
				ResearchTracker.INSTANCE.removeQueuedGoal(level, packet.playerName(), packet.toAdd());
			}
		});
	}
}
