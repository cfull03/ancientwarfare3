package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.item.ItemBackpack;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchNotes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AWCoreCreativeTabs {
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
			DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AncientWarfareCore.MOD_ID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> AW_CORE_TAB =
			CREATIVE_MODE_TABS.register("aw_core", () -> CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.tabs.awcore"))
					.withTabsBefore(CreativeModeTabs.COMBAT)
					.icon(() -> AWCoreItems.STEEL_INGOT.get().getDefaultInstance())
					.displayItems((parameters, output) -> {
						output.accept(AWCoreBlocks.ENGINEERING_STATION_ITEM.get());
						output.accept(AWCoreBlocks.RESEARCH_STATION_ITEM.get());
						output.accept(AWCoreItems.STEEL_INGOT.get());
						output.accept(AWCoreItems.WOODEN_HAMMER.get());
						output.accept(AWCoreItems.STONE_HAMMER.get());
						output.accept(AWCoreItems.IRON_HAMMER.get());
						output.accept(AWCoreItems.GOLD_HAMMER.get());
						output.accept(AWCoreItems.DIAMOND_HAMMER.get());
						output.accept(AWCoreItems.WOODEN_QUILL.get());
						output.accept(AWCoreItems.STONE_QUILL.get());
						output.accept(AWCoreItems.IRON_QUILL.get());
						output.accept(AWCoreItems.GOLD_QUILL.get());
						output.accept(AWCoreItems.DIAMOND_QUILL.get());
						output.accept(AWCoreItems.MANUAL.get());
						output.accept(AWCoreItems.RESEARCH_BOOK.get());
						ItemResearchNotes.addNotesForAllGoals(output::accept);
						ItemBackpack.addAllSizes(output::accept);
						output.accept(AWCoreItems.INFO_TOOL.get());
						output.accept(AWCoreItems.WOODEN_GEAR.get());
						output.accept(AWCoreItems.IRON_GEAR.get());
						output.accept(AWCoreItems.STEEL_GEAR.get());
						output.accept(AWCoreItems.WOODEN_BEARINGS.get());
						output.accept(AWCoreItems.IRON_BEARINGS.get());
						output.accept(AWCoreItems.STEEL_BEARINGS.get());
						output.accept(AWCoreItems.WOODEN_SHAFT.get());
						output.accept(AWCoreItems.IRON_SHAFT.get());
						output.accept(AWCoreItems.STEEL_SHAFT.get());
					})
					.build());

	private AWCoreCreativeTabs() {}
}
