package com.chrisfull03.ancientwarfare3.core.network;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.client.ClientManualReload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Clientbound noop payload: clears and reloads {@code manual_content} registry JSON (AW2 PACKET_MANUAL_RELOAD).
 */
public record PacketManualReload() implements CustomPacketPayload {
	public static final PacketManualReload INSTANCE = new PacketManualReload();

	public static final Type<PacketManualReload> TYPE =
			new Type<>(ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, "manual_reload"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PacketManualReload> STREAM_CODEC =
			StreamCodec.unit(INSTANCE);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handleClient(PacketManualReload packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (FMLEnvironment.dist == Dist.CLIENT) {
				ClientManualReload.reload();
			}
		});
	}
}
