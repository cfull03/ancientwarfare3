package com.chrisfull03.ancientwarfare3.core.network;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketResearchInit(CompoundTag data) implements CustomPacketPayload {
	public static final Type<PacketResearchInit> TYPE =
			new Type<>(ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, "research_init"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PacketResearchInit> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.COMPOUND_TAG,
			PacketResearchInit::data,
			PacketResearchInit::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handleClient(PacketResearchInit packet, IPayloadContext context) {
		context.enqueueWork(() -> ResearchTracker.INSTANCE.applyClientInit(packet.data()));
	}
}
