package com.chrisfull03.ancientwarfare3.npc;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.util.SortItemsFirstComparator;
import com.chrisfull03.ancientwarfare3.npc.init.AWNPCItems;
import com.chrisfull03.ancientwarfare3.npc.item.ItemCommandBaton;
import com.chrisfull03.ancientwarfare3.npc.item.ItemOrders;

import java.util.Comparator;

import static com.chrisfull03.ancientwarfare3.npc.init.AWNPCBlocks.TOWN_HALL;
import static com.chrisfull03.ancientwarfare3.npc.init.AWNPCItems.BARD_INSTRUMENT;
import static com.chrisfull03.ancientwarfare3.npc.init.AWNPCItems.NPC_SPAWNER;

public class AWNPCTab extends CreativeTabs {
	public AWNPCTab() {
		super("tabs.npc");
	}

	@Override
	public ItemStack getTabIconItem() {
		return new ItemStack(AWNPCItems.NPC_SPAWNER);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void displayAllRelevantItems(NonNullList<ItemStack> items) {
		super.displayAllRelevantItems(items);
		items.sort(getComparator());
	}

	private Comparator<ItemStack> comparator = null;

	private Comparator<ItemStack> getComparator() {
		if (comparator == null) {
			comparator = new SortItemsFirstComparator(
					TOWN_HALL,
					ItemOrders.class,
					ItemCommandBaton.class,
					BARD_INSTRUMENT,
					NPC_SPAWNER
			);
		}

		return comparator;
	}
}
