package com.chrisfull03.ancientwarfare3.core.network;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.input.IItemKeyInterface;
import com.chrisfull03.ancientwarfare3.core.input.IItemKeyInterface.ItemAltFunction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Serverbound: client pressed an alt item-use keybind (AW2 PACKET_ITEM_KEY_INTERFACE).
 */
public record PacketItemInteraction(byte altFunction) implements CustomPacketPayload {
	public static final Type<PacketItemInteraction> TYPE =
			new Type<>(ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, "item_interaction"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PacketItemInteraction> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.BYTE,
			PacketItemInteraction::altFunction,
			PacketItemInteraction::new
	);

	public static PacketItemInteraction of(ItemAltFunction altFunction) {
		return new PacketItemInteraction((byte) altFunction.ordinal());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(PacketItemInteraction packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			Player player = context.player();
			if (!executeKeyPress(player, InteractionHand.MAIN_HAND, packet.altFunction())) {
				executeKeyPress(player, InteractionHand.OFF_HAND, packet.altFunction());
			}
		});
	}

	private static boolean executeKeyPress(Player player, InteractionHand hand, byte altFunction) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.isEmpty()) {
			return false;
		}
		ItemAltFunction[] values = ItemAltFunction.values();
		if (altFunction >= 0 && altFunction < values.length && stack.getItem() instanceof IItemKeyInterface keyItem) {
			keyItem.onKeyAction(player, stack, values[altFunction]);
			return true;
		}
		return false;
	}

	public static void sendToServer(ItemAltFunction altFunction) {
		PacketDistributor.sendToServer(of(altFunction));
	}
}
