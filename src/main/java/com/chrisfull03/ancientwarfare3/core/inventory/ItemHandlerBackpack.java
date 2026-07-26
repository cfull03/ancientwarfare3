package com.chrisfull03.ancientwarfare3.core.inventory;

import com.chrisfull03.ancientwarfare3.core.init.AWCoreDataComponents;
import com.chrisfull03.ancientwarfare3.core.item.ItemBackpack;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ComponentItemHandler;

/**
 * Backpack inventory backed by {@link AWCoreDataComponents#BACKPACK_ITEMS}.
 * Rejects placing a backpack inside itself (AW2 parity).
 */
public class ItemHandlerBackpack extends ComponentItemHandler {
	public ItemHandlerBackpack(ItemStack backpackStack) {
		super(backpackStack, AWCoreDataComponents.BACKPACK_ITEMS.get(), ItemBackpack.getSlotCount(backpackStack));
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return !(stack.getItem() instanceof ItemBackpack) && super.isItemValid(slot, stack);
	}
}
