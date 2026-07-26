package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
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
						output.accept(AWCoreItems.RESEARCH_NOTE.get());
						output.accept(AWCoreItems.BACKPACK.get());
						output.accept(AWCoreItems.INFO_TOOL.get());
					})
					.build());

	private AWCoreCreativeTabs() {}
}
