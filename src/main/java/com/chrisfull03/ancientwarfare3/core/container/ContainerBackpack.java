package com.chrisfull03.ancientwarfare3.core.container;

import com.chrisfull03.ancientwarfare3.core.init.AWCoreMenus;
import com.chrisfull03.ancientwarfare3.core.inventory.ItemHandlerBackpack;
import com.chrisfull03.ancientwarfare3.core.item.ItemBackpack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerCopySlot;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * Backpack menu — AW2 {@code ContainerBackpack} layout (rows of 9 + player inv).
 */
public class ContainerBackpack extends ContainerBase {
	public final int backpackSlotIndex;
	public final InteractionHand hand;
	public final int guiHeight;

	private final IItemHandler handler;

	public ContainerBackpack(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
		this(containerId, playerInventory, buffer.readEnum(InteractionHand.class));
	}

	public ContainerBackpack(int containerId, Inventory playerInventory, InteractionHand hand) {
		super(AWCoreMenus.BACKPACK.get(), containerId, playerInventory);
		this.hand = hand;
		ItemStack backpackStack = player.getItemInHand(hand);
		this.backpackSlotIndex = hand == InteractionHand.MAIN_HAND ? playerInventory.selected : -1;
		this.handler = new ItemHandlerBackpack(backpackStack);

		for (int i = 0; i < handler.getSlots(); i++) {
			int xPos = (i % 9) * 18 + 8;
			int yPos = (i / 9) * 18 + 8;
			addSlot(new ItemHandlerCopySlot(new SlotItemHandler(handler, i, xPos, yPos) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return !(stack.getItem() instanceof ItemBackpack) && super.mayPlace(stack);
				}
			}));
		}

		int height = (ItemBackpack.getSizeIndex(backpackStack) + 1) * 18 + 8;
		guiHeight = addPlayerSlotsSkippingBackpack(8, height + 8, 4) + 8;
	}

	/**
	 * Like {@link #addPlayerSlots(int, int, int)} but omits the hotbar slot holding this backpack
	 * so it cannot be moved while open (AW2 parity).
	 */
	private int addPlayerSlotsSkippingBackpack(int tx, int ty, int gap) {
		Inventory inv = player.getInventory();
		int added = 0;
		for (int x = 0; x < 9; ++x) {
			if (x == backpackSlotIndex) {
				continue;
			}
			addSlot(new Slot(inv, x, tx + x * 18, ty + gap + 3 * 18));
			added++;
		}
		for (int y = 0; y < 3; ++y) {
			for (int x = 0; x < 9; ++x) {
				addSlot(new Slot(inv, y * 9 + x + 9, tx + x * 18, ty + y * 18));
				added++;
			}
		}
		playerSlots = added;
		return ty + (4 * 18) + gap;
	}

	@Override
	public void clicked(int slotId, int button, ClickType clickType, Player clickPlayer) {
		// Block hotbar number-key swap onto the open backpack slot
		if (clickType == ClickType.SWAP && button == backpackSlotIndex) {
			return;
		}
		super.clicked(slotId, button, clickType, clickPlayer);
	}

	@Override
	public boolean stillValid(Player player) {
		ItemStack held = player.getItemInHand(hand);
		return held.getItem() instanceof ItemBackpack;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotClickedIndex) {
		ItemStack slotStackCopy = ItemStack.EMPTY;
		Slot theSlot = this.slots.get(slotClickedIndex);
		int size = handler.getSlots();
		if (theSlot != null && theSlot.hasItem()) {
			ItemStack slotStack = theSlot.getItem();
			slotStackCopy = slotStack.copy();
			if (slotClickedIndex < size) {
				if (!this.moveItemStackTo(slotStack, size, size + playerSlots, false)) {
					return ItemStack.EMPTY;
				}
			} else {
				if (slotStack.getItem() instanceof ItemBackpack
						|| !this.moveItemStackTo(slotStack, 0, size, false)) {
					return ItemStack.EMPTY;
				}
			}
			if (slotStack.isEmpty()) {
				theSlot.set(ItemStack.EMPTY);
			} else {
				theSlot.setChanged();
			}
			if (slotStack.getCount() == slotStackCopy.getCount()) {
				return ItemStack.EMPTY;
			}
			theSlot.onTake(player, slotStack);
		}
		return slotStackCopy;
	}
}
