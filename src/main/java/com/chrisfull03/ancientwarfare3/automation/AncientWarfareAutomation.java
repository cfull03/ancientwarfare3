package com.chrisfull03.ancientwarfare3.automation;

import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationConfig;
import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationBlockEntities;
import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationBlocks;
import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationCreativeTabs;
import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationItems;
import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationMenus;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Ancient Warfare Automation — NeoForge 1.21.1 entrypoint.
 * Depends on Core ({@code ancientwarfare}). Stage A2: torque shaft + hand-cranked generator.
 */
@Mod(AncientWarfareAutomation.MOD_ID)
public class AncientWarfareAutomation {
	public static final String MOD_ID = "ancientwarfareautomation";
	public static final Logger LOG = LogUtils.getLogger();

	public AncientWarfareAutomation(IEventBus modEventBus, ModContainer modContainer) {
		modContainer.registerConfig(ModConfig.Type.COMMON, AWAutomationConfig.SPEC,
				"ancientwarfare/AncientWarfareAutomation.toml");

		AWAutomationBlocks.BLOCKS.register(modEventBus);
		AWAutomationItems.ITEMS.register(modEventBus);
		AWAutomationBlockEntities.BLOCK_ENTITIES.register(modEventBus);
		AWAutomationMenus.MENUS.register(modEventBus);
		AWAutomationCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

		LOG.info("Ancient Warfare Automation initializing (NeoForge 1.21.1 port — torque foundation)");
	}
}
