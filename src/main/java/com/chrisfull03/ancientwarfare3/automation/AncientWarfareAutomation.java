package com.chrisfull03.ancientwarfare3.automation;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(AncientWarfareAutomation.MOD_ID)
public class AncientWarfareAutomation {
	public static final String MOD_ID = "ancientwarfareautomation";
	public static final Logger LOG = LogUtils.getLogger();

	public AncientWarfareAutomation(IEventBus modEventBus, ModContainer modContainer) {
		LOG.info("Ancient Warfare Automation initializing (stub — port in progress)");
	}
}
