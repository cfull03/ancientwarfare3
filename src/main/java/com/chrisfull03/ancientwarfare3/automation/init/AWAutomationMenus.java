package com.chrisfull03.ancientwarfare3.automation.init;

import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Automation MenuType registry (worksite / warehouse / mailbox / generators). Empty skeleton.
 */
public final class AWAutomationMenus {
	public static final DeferredRegister<MenuType<?>> MENUS =
			DeferredRegister.create(Registries.MENU, AncientWarfareAutomation.MOD_ID);

	private AWAutomationMenus() {}
}
