package com.chrisfull03.ancientwarfare3.core.network;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketGui(CompoundTag data) implements CustomPacketPayload {
	public static final Type<PacketGui> TYPE =
			new Type<>(ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, "gui"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PacketGui> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.COMPOUND_TAG,
			PacketGui::data,
			PacketGui::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(PacketGui packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (context.player().containerMenu instanceof ContainerBase container) {
				container.onPacketData(packet.data());
			} else {
				AncientWarfareCore.LOG.error("Invalid container for GUI packet: {}", context.player().containerMenu);
			}
		});
	}

	public static void sendToServer(CompoundTag data) {
		net.neoforged.neoforge.network.PacketDistributor.sendToServer(new PacketGui(data));
	}

	public static void sendToPlayer(ServerPlayer player, CompoundTag data) {
		net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new PacketGui(data));
	}
}
