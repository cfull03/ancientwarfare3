package com.chrisfull03.ancientwarfare3.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class InventoryTools {
	private InventoryTools() {
	}

	public static List<ItemStack> insertItems(IItemHandler handler, List<ItemStack> stacks, boolean simulate) {
		NonNullList<ItemStack> remainingItems = NonNullList.create();
		if (simulate) {
			handler = cloneItemHandler(handler);
		}
		for (ItemStack stack : stacks) {
			ItemStack remainingItem = insertItem(handler, stack, false);
			if (!remainingItem.isEmpty()) {
				remainingItems.add(remainingItem);
			}
		}
		return remainingItems;
	}

	public static IItemHandlerModifiable cloneItemHandler(IItemHandler handler) {
		ItemStackHandler copy = new ItemStackHandler(handler.getSlots()) {
			@Override
			public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
				return canInsert(slot, stack) ? super.insertItem(slot, stack.copy(), simulate) : stack;
			}

			private boolean canInsert(int slot, ItemStack stack) {
				ItemStack remainingStack = handler.insertItem(slot, stack, true);
				return remainingStack.isEmpty() || remainingStack.getCount() != stack.getCount();
			}
		};

		for (int slot = 0; slot < handler.getSlots(); slot++) {
			copy.setStackInSlot(slot, handler.getStackInSlot(slot).copy());
		}
		return copy;
	}

	public static ItemStack insertItem(IItemHandler handler, ItemStack stack) {
		return insertItem(handler, stack, false);
	}

	public static ItemStack insertItem(IItemHandler handler, ItemStack stack, boolean simulate) {
		ItemStack remaining = stack.copy();
		for (int slot = 0; slot < handler.getSlots(); slot++) {
			remaining = handler.insertItem(slot, remaining, simulate);
			if (remaining.isEmpty()) {
				break;
			}
		}
		return remaining;
	}

	public static ItemStack removeItems(IItemHandler handler, ItemStack filter, int quantity) {
		return removeItems(handler, filter, quantity, false);
	}

	public static ItemStack removeItems(IItemHandler handler, ItemStack filter, int quantity, boolean simulate) {
		if (quantity <= 0) {
			return ItemStack.EMPTY;
		}
		if (quantity > filter.getMaxStackSize()) {
			quantity = filter.getMaxStackSize();
		}
		int returnCount = 0;
		for (int index = 0; index < handler.getSlots(); index++) {
			ItemStack slotStack = handler.getStackInSlot(index);
			if (slotStack.isEmpty() || !doItemStacksMatchRelaxed(filter, slotStack)) {
				continue;
			}

			int toMove = Math.min(quantity - returnCount, slotStack.getCount());
			ItemStack extractedStack = handler.extractItem(index, toMove, simulate);
			returnCount += extractedStack.getCount();
			if (quantity - returnCount <= 0) {
				break;
			}
		}
		if (returnCount > 0) {
			ItemStack returnStack = filter.copy();
			returnStack.setCount(returnCount);
			return returnStack;
		}
		return ItemStack.EMPTY;
	}

	public static boolean hasCountOrMore(IItemHandler handler, ItemStack filterStack) {
		return hasCountOrMore(handler, s -> doItemStacksMatch(s, filterStack), filterStack.getCount());
	}

	private static boolean hasCountOrMore(IItemHandler handler, Predicate<ItemStack> filter, int minimumCount) {
		if (handler.getSlots() <= 0) {
			return false;
		}
		int count = 0;
		for (int slot = 0; slot < handler.getSlots(); slot++) {
			ItemStack stack = handler.getStackInSlot(slot);
			if (filter.test(stack)) {
				count += stack.getCount();
				if (count >= minimumCount) {
					return true;
				}
			}
		}
		return false;
	}

	public static boolean doItemStacksMatchRelaxed(ItemStack stack1, ItemStack stack2) {
		if (stack1 == stack2) {
			return true;
		}
		return ItemStack.isSameItemSameComponents(stack1, stack2);
	}

	public static boolean doItemStacksMatch(ItemStack stackA, ItemStack stackB) {
		if (stackA.isEmpty() && stackB.isEmpty()) {
			return true;
		}
		return ItemStack.isSameItemSameComponents(stackA, stackB);
	}

	public static void dropItemInWorld(Level world, ItemStack item, BlockPos pos) {
		dropItemInWorld(world, item, pos.getX(), pos.getY(), pos.getZ());
	}

	public static void dropItemInWorld(Level world, ItemStack item, double x, double y, double z) {
		if (world.isClientSide || item.isEmpty()) {
			return;
		}
		Containers.dropItemStack(world, x, y, z, item);
	}

	public static CompoundTag writeInventoryToNBT(Container inventory, CompoundTag tag, HolderLookup.Provider registries) {
		ListTag itemList = new ListTag();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack item = inventory.getItem(i);
			if (item.isEmpty()) {
				continue;
			}
			CompoundTag itemTag = new CompoundTag();
			itemTag.putShort("slot", (short) i);
			itemTag.put("stack", item.save(registries));
			itemList.add(itemTag);
		}
		tag.put("itemList", itemList);
		return tag;
	}

	public static void readInventoryFromNBT(Container inventory, CompoundTag tag, HolderLookup.Provider registries) {
		if (!tag.contains("itemList", Tag.TAG_LIST)) {
			return;
		}
		ListTag itemList = tag.getList("itemList", Tag.TAG_COMPOUND);
		for (int i = 0; i < itemList.size(); i++) {
			CompoundTag itemTag = itemList.getCompound(i);
			int slot = itemTag.getShort("slot");
			ItemStack item = ItemStack.parseOptional(registries, itemTag.getCompound("stack"));
			if (slot >= 0 && slot < inventory.getContainerSize()) {
				inventory.setItem(slot, item);
			}
		}
	}

	public static void dropItemsInWorld(Level world, Container inventory, BlockPos pos) {
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			dropItemInWorld(world, inventory.getItem(slot), pos);
		}
	}

	public static void dropItemsInWorld(Level world, IItemHandler handler, BlockPos pos) {
		for (int slot = 0; slot < handler.getSlots(); slot++) {
			dropItemInWorld(world, handler.getStackInSlot(slot), pos);
		}
	}

	public static void dropItemsInWorld(Level world, NonNullList<ItemStack> stacks, BlockPos pos) {
		for (ItemStack stack : stacks) {
			dropItemInWorld(world, stack, pos);
		}
	}

	public static NonNullList<ItemStack> getItems(IItemHandler handler) {
		NonNullList<ItemStack> ret = NonNullList.create();
		for (int slot = 0; slot < handler.getSlots(); slot++) {
			ItemStack slotStack = handler.getStackInSlot(slot);
			if (!slotStack.isEmpty()) {
				ret.add(slotStack);
			}
		}
		return ret;
	}

	public static NonNullList<ItemStack> removeItems(NonNullList<ItemStack> stacks, NonNullList<ItemStack> stacksToRemove) {
		return stacks.stream().filter(s -> stacksToRemove.stream().noneMatch(r -> doItemStacksMatch(s, r)))
				.collect(Collectors.toCollection(NonNullList::create));
	}

	public static NonNullList<ItemStack> removeItems(IItemHandler handler, NonNullList<ItemStack> stacks) {
		return removeItems(handler, stacks, false);
	}

	public static NonNullList<ItemStack> removeItems(IItemHandler handler, NonNullList<ItemStack> stacks, boolean simulate) {
		NonNullList<ItemStack> extractedItems = NonNullList.create();
		if (simulate) {
			handler = cloneItemHandler(handler);
		}
		for (ItemStack stack : stacks) {
			ItemStack extracted = removeItem(handler, stack, false);
			if (!extracted.isEmpty()) {
				extractedItems.add(extracted);
			}
		}
		return extractedItems;
	}

	private static ItemStack removeItem(IItemHandler handler, ItemStack stack, boolean simulate) {
		ItemStack extracted = ItemStack.EMPTY;
		for (int slot = 0; slot < handler.getSlots(); slot++) {
			ItemStack slotStack = handler.getStackInSlot(slot);
			if (doItemStacksMatchRelaxed(stack, slotStack)) {
				extracted = handler.extractItem(slot, stack.getCount(), simulate);
				if (extracted.getCount() == stack.getCount()) {
					break;
				}
			}
		}
		return extracted;
	}

	public static void insertOrDropItem(IItemHandler handler, ItemStack stack, Level world, BlockPos pos) {
		ItemStack remaining = insertItem(handler, stack, false);
		if (!remaining.isEmpty()) {
			dropItemInWorld(world, remaining, pos);
		}
	}

	public static void insertOrDropItems(IItemHandler handler, List<ItemStack> stacks, Level world, BlockPos pos) {
		for (ItemStack stack : stacks) {
			insertOrDropItem(handler, stack, world, pos);
		}
	}
}
