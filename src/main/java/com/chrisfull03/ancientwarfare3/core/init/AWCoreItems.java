package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchBook;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchNotes;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Core item registry. Component meta-subtypes from AW2 are split into separate items.
 */
public final class AWCoreItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AncientWarfareCore.MOD_ID);

	public static final DeferredItem<Item> STEEL_INGOT = ITEMS.registerSimpleItem("steel_ingot");

	public static final DeferredItem<Item> WOODEN_HAMMER = ITEMS.registerSimpleItem("wooden_hammer");
	public static final DeferredItem<Item> STONE_HAMMER = ITEMS.registerSimpleItem("stone_hammer");
	public static final DeferredItem<Item> IRON_HAMMER = ITEMS.registerSimpleItem("iron_hammer");
	public static final DeferredItem<Item> GOLD_HAMMER = ITEMS.registerSimpleItem("gold_hammer");
	public static final DeferredItem<Item> DIAMOND_HAMMER = ITEMS.registerSimpleItem("diamond_hammer");

	public static final DeferredItem<Item> WOODEN_QUILL = ITEMS.registerSimpleItem("wooden_quill");
	public static final DeferredItem<Item> STONE_QUILL = ITEMS.registerSimpleItem("stone_quill");
	public static final DeferredItem<Item> IRON_QUILL = ITEMS.registerSimpleItem("iron_quill");
	public static final DeferredItem<Item> GOLD_QUILL = ITEMS.registerSimpleItem("gold_quill");
	public static final DeferredItem<Item> DIAMOND_QUILL = ITEMS.registerSimpleItem("diamond_quill");

	public static final DeferredItem<Item> MANUAL = ITEMS.registerSimpleItem("manual");
	public static final DeferredItem<ItemResearchBook> RESEARCH_BOOK = ITEMS.register("research_book", ItemResearchBook::new);
	public static final DeferredItem<ItemResearchNotes> RESEARCH_NOTE = ITEMS.register("research_note", ItemResearchNotes::new);
	public static final DeferredItem<Item> BACKPACK = ITEMS.registerSimpleItem("backpack");
	public static final DeferredItem<Item> INFO_TOOL = ITEMS.registerSimpleItem("info_tool");

	// Former ItemComponent damage subtypes
	public static final DeferredItem<Item> WOODEN_GEAR = ITEMS.registerSimpleItem("wooden_gear");
	public static final DeferredItem<Item> IRON_GEAR = ITEMS.registerSimpleItem("iron_gear");
	public static final DeferredItem<Item> STEEL_GEAR = ITEMS.registerSimpleItem("steel_gear");
	public static final DeferredItem<Item> WOODEN_BEARINGS = ITEMS.registerSimpleItem("wooden_bearings");
	public static final DeferredItem<Item> IRON_BEARINGS = ITEMS.registerSimpleItem("iron_bearings");
	public static final DeferredItem<Item> STEEL_BEARINGS = ITEMS.registerSimpleItem("steel_bearings");
	public static final DeferredItem<Item> WOODEN_SHAFT = ITEMS.registerSimpleItem("wooden_shaft");
	public static final DeferredItem<Item> IRON_SHAFT = ITEMS.registerSimpleItem("iron_shaft");
	public static final DeferredItem<Item> STEEL_SHAFT = ITEMS.registerSimpleItem("steel_shaft");

	private AWCoreItems() {}
}
