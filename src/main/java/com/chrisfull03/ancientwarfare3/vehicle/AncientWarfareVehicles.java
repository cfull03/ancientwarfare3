package com.chrisfull03.ancientwarfare3.vehicle;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(AncientWarfareVehicles.MOD_ID)
public class AncientWarfareVehicles {
	public static final String MOD_ID = "ancientwarfarevehicle";
	public static final Logger LOG = LogUtils.getLogger();

	public AncientWarfareVehicles(IEventBus modEventBus, ModContainer modContainer) {
		LOG.info("Ancient Warfare Vehicles initializing (stub — port in progress)");
	}
}
