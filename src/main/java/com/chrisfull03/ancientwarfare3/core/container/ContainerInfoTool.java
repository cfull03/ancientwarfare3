package com.chrisfull03.ancientwarfare3.core.container;

import com.chrisfull03.ancientwarfare3.core.init.AWCoreMenus;
import com.chrisfull03.ancientwarfare3.core.item.ItemInfoTool;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

/**
 * Info tool menu — click a player-inventory slot to dump stack info (AW2 {@code ContainerInfoTool}).
 */
public class ContainerInfoTool extends ContainerBase {
	private final InteractionHand hand;
	private final ItemStack infoTool;
	public final int guiHeight;

	public ContainerInfoTool(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
		this(containerId, playerInventory, buffer.readEnum(InteractionHand.class));
	}

	public ContainerInfoTool(int containerId, Inventory playerInventory, InteractionHand hand) {
		super(AWCoreMenus.INFO_TOOL.get(), containerId, playerInventory);
		this.hand = hand;
		this.infoTool = player.getItemInHand(hand);
		this.guiHeight = addPlayerSlots(8) + 8;
	}

	/**
	 * Dump the stack in the clicked slot using the held info tool's mode.
	 * Invoked from the client GUI (clipboard); also safe if called on server (chat only).
	 */
	public void printItemInfo(int slotId) {
		if (slotId < 0 || slotId >= slots.size()) {
			return;
		}
		ItemStack stack = slots.get(slotId).getItem();
		if (!stack.isEmpty() && infoTool.getItem() instanceof ItemInfoTool tool) {
			tool.printItemInfo(player, infoTool, stack);
		}
	}

	@Override
	public void clicked(int slotId, int button, ClickType clickType, Player clickPlayer) {
		// AW2: slot clicks dump info instead of moving items.
		printItemInfo(slotId);
	}

	@Override
	public boolean stillValid(Player player) {
		return player.getItemInHand(hand).getItem() instanceof ItemInfoTool;
	}
}
