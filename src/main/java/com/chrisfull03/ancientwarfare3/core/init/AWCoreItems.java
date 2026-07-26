package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Core item registry (NeoForge DeferredRegister).
 * <p>
 * Item ids match AW2 so existing textures under
 * {@code assets/ancientwarfare/textures/items/...} continue to resolve once
 * models/item JSON is wired (or via datagen).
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
	public static final DeferredItem<Item> RESEARCH_BOOK = ITEMS.registerSimpleItem("research_book");
	public static final DeferredItem<Item> RESEARCH_NOTE = ITEMS.registerSimpleItem("research_note");
	public static final DeferredItem<Item> BACKPACK = ITEMS.registerSimpleItem("backpack");
	public static final DeferredItem<Item> INFO_TOOL = ITEMS.registerSimpleItem("info_tool");

	private AWCoreItems() {}
}
