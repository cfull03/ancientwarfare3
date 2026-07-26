package com.chrisfull03.ancientwarfare3.npc;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(AncientWarfareNPC.MOD_ID)
public class AncientWarfareNPC {
	public static final String MOD_ID = "ancientwarfarenpc";
	public static final Logger LOG = LogUtils.getLogger();

	public AncientWarfareNPC(IEventBus modEventBus, ModContainer modContainer) {
		LOG.info("Ancient Warfare NPCs initializing (stub — port in progress)");
	}
}
