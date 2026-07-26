package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.item.ItemBackpack;
import com.chrisfull03.ancientwarfare3.core.item.ItemHammer;
import com.chrisfull03.ancientwarfare3.core.item.ItemInfoTool;
import com.chrisfull03.ancientwarfare3.core.item.ItemManual;
import com.chrisfull03.ancientwarfare3.core.item.ItemQuill;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchBook;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchNotes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Core item registry. Component meta-subtypes from AW2 are split into separate items.
 */
public final class AWCoreItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AncientWarfareCore.MOD_ID);

	public static final DeferredItem<Item> STEEL_INGOT = ITEMS.registerSimpleItem("steel_ingot");

	public static final DeferredItem<ItemHammer> WOODEN_HAMMER = ITEMS.register("wooden_hammer", () -> new ItemHammer(Tiers.WOOD));
	public static final DeferredItem<ItemHammer> STONE_HAMMER = ITEMS.register("stone_hammer", () -> new ItemHammer(Tiers.STONE));
	public static final DeferredItem<ItemHammer> IRON_HAMMER = ITEMS.register("iron_hammer", () -> new ItemHammer(Tiers.IRON));
	public static final DeferredItem<ItemHammer> GOLD_HAMMER = ITEMS.register("gold_hammer", () -> new ItemHammer(Tiers.GOLD));
	public static final DeferredItem<ItemHammer> DIAMOND_HAMMER = ITEMS.register("diamond_hammer", () -> new ItemHammer(Tiers.DIAMOND));

	public static final DeferredItem<ItemQuill> WOODEN_QUILL = ITEMS.register("wooden_quill", () -> new ItemQuill(Tiers.WOOD));
	public static final DeferredItem<ItemQuill> STONE_QUILL = ITEMS.register("stone_quill", () -> new ItemQuill(Tiers.STONE));
	public static final DeferredItem<ItemQuill> IRON_QUILL = ITEMS.register("iron_quill", () -> new ItemQuill(Tiers.IRON));
	public static final DeferredItem<ItemQuill> GOLD_QUILL = ITEMS.register("gold_quill", () -> new ItemQuill(Tiers.GOLD));
	public static final DeferredItem<ItemQuill> DIAMOND_QUILL = ITEMS.register("diamond_quill", () -> new ItemQuill(Tiers.DIAMOND));

	public static final DeferredItem<ItemManual> MANUAL = ITEMS.register("manual", ItemManual::new);
	public static final DeferredItem<ItemResearchBook> RESEARCH_BOOK = ITEMS.register("research_book", ItemResearchBook::new);
	public static final DeferredItem<ItemResearchNotes> RESEARCH_NOTE = ITEMS.register("research_note", ItemResearchNotes::new);
	public static final DeferredItem<ItemBackpack> BACKPACK = ITEMS.register("backpack", ItemBackpack::new);
	public static final DeferredItem<ItemInfoTool> INFO_TOOL = ITEMS.register("info_tool", ItemInfoTool::new);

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
