package com.chrisfull03.ancientwarfare3.automation;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.automation.block.BlockChunkLoaderSimple;
import com.chrisfull03.ancientwarfare3.automation.block.BlockFlywheelStorage;
import com.chrisfull03.ancientwarfare3.automation.block.BlockTorqueBase;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWarehouseStorage;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreItems;
import com.chrisfull03.ancientwarfare3.core.util.SortItemsFirstComparator;

import java.util.Comparator;

import static com.chrisfull03.ancientwarfare3.automation.init.AWAutomationBlocks.*;

public class AWAutomationTab extends CreativeTabs {
	public AWAutomationTab() {
		super("tabs.automation");
	}

	@Override
	public ItemStack getTabIconItem() {
		return new ItemStack(AWCoreItems.IRON_HAMMER);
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
					TREE_FARM,
					CROP_FARM,
					FRUIT_FARM,
					ANIMAL_FARM,
					FISH_FARM,
					QUARRY,
					AUTO_CRAFTING,
					WAREHOUSE_CONTROL,
					WAREHOUSE_INTERFACE, WAREHOUSE_CRAFTING,
					BlockWarehouseStorage.class,
					WAREHOUSE_STOCK_VIEWER,
					WAREHOUSE_STOCK_LINKER,
					MAILBOX,
					BlockTorqueBase.class,
					BlockFlywheelStorage.class,
					WINDMILL_BLADE,
					BlockChunkLoaderSimple.class
			);
		}

		return comparator;
	}
}
