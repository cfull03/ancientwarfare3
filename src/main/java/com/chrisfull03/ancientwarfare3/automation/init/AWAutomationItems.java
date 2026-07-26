package com.chrisfull03.ancientwarfare3.automation.init;

import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Automation item registry. Block items are registered from {@link AWAutomationBlocks}.
 */
public final class AWAutomationItems {
	public static final DeferredRegister.Items ITEMS =
			DeferredRegister.createItems(AncientWarfareAutomation.MOD_ID);

	private AWAutomationItems() {}
}
