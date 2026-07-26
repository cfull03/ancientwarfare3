package com.chrisfull03.ancientwarfare3.automation.init;

import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Automation creative tab (AW2 {@code AWAutomationTab} / {@code tabs.automation}).
 * Display list stays empty until blocks/items are registered.
 */
public final class AWAutomationCreativeTabs {
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
			DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AncientWarfareAutomation.MOD_ID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> AUTOMATION_TAB =
			CREATIVE_MODE_TABS.register("automation", () -> CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.tabs.automation"))
					.withTabsBefore(CreativeModeTabs.COMBAT)
					.icon(() -> AWCoreItems.IRON_HAMMER.get().getDefaultInstance())
					.displayItems((parameters, output) -> {
						// Populated as Automation blocks/items are ported.
					})
					.build());

	private AWAutomationCreativeTabs() {}
}
