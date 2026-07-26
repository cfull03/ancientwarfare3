package com.chrisfull03.ancientwarfare3.core.network;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.input.IScrollableItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Serverbound: sneak+scroll on an {@link IScrollableItem} (AW2 PACKET_ITEM_MOUSE_SCROLL).
 */
public record PacketItemMouseScroll(boolean scrollUp) implements CustomPacketPayload {
	public static final Type<PacketItemMouseScroll> TYPE =
			new Type<>(ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, "item_mouse_scroll"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PacketItemMouseScroll> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL,
			PacketItemMouseScroll::scrollUp,
			PacketItemMouseScroll::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(PacketItemMouseScroll packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			Player player = context.player();
			ItemStack stack = player.getMainHandItem();
			if (stack.getItem() instanceof IScrollableItem scrollable) {
				if (packet.scrollUp()) {
					scrollable.onScrollUp(player.level(), player, stack);
				} else {
					scrollable.onScrollDown(player.level(), player, stack);
				}
			}
		});
	}

	public static void sendToServer(boolean scrollUp) {
		PacketDistributor.sendToServer(new PacketItemMouseScroll(scrollUp));
	}
}
