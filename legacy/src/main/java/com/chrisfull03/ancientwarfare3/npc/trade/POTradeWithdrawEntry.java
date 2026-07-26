package com.chrisfull03.ancientwarfare3.npc.trade;

import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import com.chrisfull03.ancientwarfare3.core.util.InventoryTools;

public final class POTradeWithdrawEntry extends POTradeTransferEntry {

	@Override
	protected TransferType getDefaultType() {
		return POTradeWithdrawType.ALL_OF;
	}

	@Override
	public void toggleType() {
		int o = getType().ordinal();
		o++;
		if (o >= POTradeWithdrawType.values().length) {
			o = 0;
		}
		setType(getTypeFrom(o));
	}

	@Override
	protected TransferType getTypeFrom(int type) {
		return POTradeWithdrawType.values()[type];
	}

	public enum POTradeWithdrawType implements TransferType {
		ALL_OF {
			@Override
			public void doTransfer(IItemHandler storage, IItemHandler move, ItemStack filter) {
				int count = InventoryTools.getCountOf(move, filter);
				if (count > 0) {
					InventoryTools.transferItems(move, storage, filter, count);
				}
			}
		}, FILL_TO {
			@Override
			public void doTransfer(IItemHandler storage, IItemHandler move, ItemStack filter) {
				int count = InventoryTools.getCountOf(storage, filter);
				if (count < filter.getCount()) {
					InventoryTools.transferItems(move, storage, filter, filter.getCount() - count);
				}
			}
		}
	}
}
