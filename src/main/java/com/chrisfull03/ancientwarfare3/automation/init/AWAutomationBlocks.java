package com.chrisfull03.ancientwarfare3.automation.init;

import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Automation block registry. Keep AW2 registry names ({@code quarry}, {@code torque_shaft}, …)
 * when registering for asset parity. Empty skeleton — fill in Stage A2+.
 */
public final class AWAutomationBlocks {
	public static final DeferredRegister.Blocks BLOCKS =
			DeferredRegister.createBlocks(AncientWarfareAutomation.MOD_ID);

	private AWAutomationBlocks() {}
}
