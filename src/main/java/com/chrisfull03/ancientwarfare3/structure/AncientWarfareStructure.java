package com.chrisfull03.ancientwarfare3.structure;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(AncientWarfareStructure.MOD_ID)
public class AncientWarfareStructure {
	public static final String MOD_ID = "ancientwarfarestructure";
	public static final Logger LOG = LogUtils.getLogger();

	public AncientWarfareStructure(IEventBus modEventBus, ModContainer modContainer) {
		LOG.info("Ancient Warfare Structures initializing (stub — port in progress)");
	}
}
