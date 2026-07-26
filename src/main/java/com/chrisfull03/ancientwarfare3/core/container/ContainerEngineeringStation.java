package com.chrisfull03.ancientwarfare3.core.container;

import com.chrisfull03.ancientwarfare3.core.crafting.AWCraftingManager;
import com.chrisfull03.ancientwarfare3.core.crafting.ICraftingRecipe;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreMenus;
import com.chrisfull03.ancientwarfare3.core.tile.TileEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.util.InventoryTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.PlayerInvWrapper;

import java.util.List;

import static net.minecraft.world.InteractionResult.PASS;
import static net.minecraft.world.InteractionResult.SUCCESS;

public class ContainerEngineeringStation extends ContainerTileBase<TileEngineeringStation> implements ICraftingContainer {
	private static final int BOOK_SLOT = 1;
	private static final int CRAFTING_SLOT = 0;
	public final ContainerCraftingRecipeMemory containerCrafting;
	private int currentCraftTotalSize = 0;

	public ContainerEngineeringStation(int containerId, Inventory playerInventory, TileEngineeringStation tile) {
		super(AWCoreMenus.ENGINEERING_STATION.get(), containerId, playerInventory, tile);

		containerCrafting = new ContainerCraftingRecipeMemory(tileEntity.craftingRecipeMemory, player) {
			@Override
			protected OnTakeResult handleOnTake(Player player, ItemStack stack) {
				ICraftingRecipe recipe = tileEntity.craftingRecipeMemory.getRecipe();
				NonNullList<ItemStack> reusableStacks = AWCraftingManager.getReusableStacks(recipe, containerCrafting.getCraftMatrix(), player.level());
				NonNullList<ItemStack> resources = InventoryTools.removeItems(AWCraftingManager.getRecipeInventoryMatch(recipe, getCraftingStacks(),
						new CombinedInvWrapper(tileEntity.extraSlots, new ItemStackHandler(reusableStacks))), reusableStacks);
				if (!resources.isEmpty()) {
					InventoryTools.removeItems(tileEntity.extraSlots, resources);

					CommonHooks.setCraftingPlayer(player);
					NonNullList<ItemStack> remainingItems = InventoryTools.removeItems(
							tileEntity.craftingRecipeMemory.getRemainingItems(AWCraftingManager.fillCraftingMatrixFromInventory(resources)),
							reusableStacks);
					CommonHooks.setCraftingPlayer(null);
					InventoryTools.insertOrDropItems(tileEntity.extraSlots, remainingItems, tileEntity.getLevel(), tileEntity.getBlockPos());

					return new OnTakeResult(SUCCESS, stack);
				}
				return new OnTakeResult(PASS, stack);
			}

			@Override
			protected boolean canTakeStackFromOutput(Player player) {
				return true;
			}
		};
		for (Slot slot : containerCrafting.getSlots()) {
			addSlot(slot);
		}

		for (int y1 = 0; y1 < 2; y1++) {
			int y2 = y1 * 18 + 66;
			for (int x1 = 0; x1 < 9; x1++) {
				int x2 = x1 * 18 + 8;
				int slotNum = y1 * 9 + x1;
				addSlot(new SlotItemHandler(tileEntity.extraSlots, slotNum, x2, y2));
			}
		}

		addPlayerSlots(110);
	}

	public ContainerEngineeringStation(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
		this(containerId, playerInventory, getTile(playerInventory, buffer.readBlockPos()));
	}

	private static TileEngineeringStation getTile(Inventory inv, BlockPos pos) {
		if (inv.player.level().getBlockEntity(pos) instanceof TileEngineeringStation tile) {
			return tile;
		}
		throw new IllegalStateException("Missing engineering station at " + pos);
	}

	@Override
	public void handlePacketData(CompoundTag tag) {
		if (tag.contains("recipe")) {
			containerCrafting.handleRecipeUpdate(tag);
		}
	}

	@Override
	public void clicked(int slotId, int dragType, ClickType clickType, Player player) {
		super.clicked(slotId, dragType, clickType, player);
		currentCraftTotalSize = 0;
	}

	@Override
	public void initializeContents(int stateId, List<ItemStack> items, ItemStack carried) {
		containerCrafting.setOpening(true);
		super.initializeContents(stateId, items, carried);
		containerCrafting.setOpening(false);
	}

	@Override
	public void setItem(int slotId, int stateId, ItemStack stack) {
		containerCrafting.setOpening(true);
		super.setItem(slotId, stateId, stack);
		containerCrafting.setOpening(false);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotClickedIndex) {
		if (slotClickedIndex == CRAFTING_SLOT && !updateAndCheckCraftStackOrLessInTotal()) {
			return ItemStack.EMPTY;
		}

		ItemStack slotStackCopy = ItemStack.EMPTY;
		Slot theSlot = this.slots.get(slotClickedIndex);
		if (theSlot != null && theSlot.hasItem()) {
			ItemStack slotStack = theSlot.getItem();
			slotStackCopy = slotStack.copy();
			int craftSlotStart = 2;
			int storageSlotsStart = craftSlotStart + tileEntity.craftingRecipeMemory.craftMatrix.getContainerSize();
			int playerSlotStart = storageSlotsStart + tileEntity.extraSlots.getSlots();
			int playerSlotEnd = playerSlotStart + playerSlots;
			if (slotClickedIndex < craftSlotStart) {
				if (!this.moveItemStackTo(slotStack, playerSlotStart, playerSlotEnd, false)) {
					return ItemStack.EMPTY;
				}
			} else {
				if (slotClickedIndex < storageSlotsStart) {
					if (!this.moveItemStackTo(slotStack, storageSlotsStart, playerSlotStart, false)) {
						return ItemStack.EMPTY;
					}
				} else if (slotClickedIndex < playerSlotStart) {
					if (!this.moveItemStackTo(slotStack, playerSlotStart, playerSlotEnd, false)) {
						return ItemStack.EMPTY;
					}
				} else if (slotClickedIndex < playerSlotEnd && !moveItemStackTo(slotStack, BOOK_SLOT, BOOK_SLOT + 1, false)
						&& !this.moveItemStackTo(slotStack, storageSlotsStart, playerSlotStart, false)) {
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

	private boolean updateAndCheckCraftStackOrLessInTotal() {
		ItemStack craftedStack = getSlot(CRAFTING_SLOT).getItem();
		currentCraftTotalSize += craftedStack.getCount();
		return currentCraftTotalSize <= craftedStack.getMaxStackSize();
	}

	@Override
	public ContainerCraftingRecipeMemory getCraftingMemoryContainer() {
		return containerCrafting;
	}

	@Override
	public IItemHandlerModifiable[] getInventories() {
		return new IItemHandlerModifiable[] {tileEntity.extraSlots, new PlayerInvWrapper(player.getInventory())};
	}

	@Override
	public boolean pushCraftingMatrixToInventories() {
		IItemHandler craftMatrixWrapper = new InvWrapper(tileEntity.craftingRecipeMemory.craftMatrix);
		NonNullList<ItemStack> craftingItems = InventoryTools.getItems(craftMatrixWrapper);

		IItemHandler inventories = new CombinedInvWrapper(tileEntity.extraSlots, new PlayerInvWrapper(player.getInventory()));

		if (InventoryTools.insertItems(inventories, craftingItems, true).isEmpty()) {
			InventoryTools.insertItems(inventories, craftingItems, false);
			InventoryTools.removeItems(craftMatrixWrapper, craftingItems);
			return true;
		}

		return false;
	}
}
