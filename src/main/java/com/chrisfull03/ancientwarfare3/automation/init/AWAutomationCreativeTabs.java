package com.chrisfull03.ancientwarfare3.automation.init;

import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import com.chrisfull03.ancientwarfare3.automation.block.TorqueTier;
import com.chrisfull03.ancientwarfare3.automation.item.ItemBlockTorqueTile;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Automation creative tab (AW2 {@code AWAutomationTab} / {@code tabs.automation}).
 */
public final class AWAutomationCreativeTabs {
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
			DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AncientWarfareAutomation.MOD_ID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> AUTOMATION_TAB =
			CREATIVE_MODE_TABS.register("automation", () -> CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.tabs.automation"))
					.withTabsBefore(CreativeModeTabs.COMBAT)
					.icon(() -> ItemBlockTorqueTile.shaftStack(AWAutomationBlocks.TORQUE_SHAFT.get(), TorqueTier.LIGHT))
					.displayItems((parameters, output) -> {
						output.accept(ItemBlockTorqueTile.shaftStack(AWAutomationBlocks.TORQUE_SHAFT.get(), TorqueTier.LIGHT));
						output.accept(ItemBlockTorqueTile.shaftStack(AWAutomationBlocks.TORQUE_SHAFT.get(), TorqueTier.MEDIUM));
						output.accept(ItemBlockTorqueTile.shaftStack(AWAutomationBlocks.TORQUE_SHAFT.get(), TorqueTier.HEAVY));
						output.accept(AWAutomationBlocks.HAND_CRANKED_GENERATOR_ITEM.get());
					})
					.build());

	private AWAutomationCreativeTabs() {}
}
