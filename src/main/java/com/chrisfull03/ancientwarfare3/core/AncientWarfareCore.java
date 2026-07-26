package com.chrisfull03.ancientwarfare3.core;

import com.chrisfull03.ancientwarfare3.core.init.AWCoreCreativeTabs;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreItems;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

/**
 * Ancient Warfare Core — NeoForge 1.21.1 entrypoint.
 * <p>
 * Full gameplay systems are being ported from the Forge 1.12.2 sources under
 * {@code legacy/src/main/java}. This class currently boots registries so the
 * mod loads with original asset namespaces intact.
 */
@Mod(AncientWarfareCore.MOD_ID)
public class AncientWarfareCore {
	public static final String MOD_ID = "ancientwarfare";
	public static final Logger LOG = LogUtils.getLogger();

	public AncientWarfareCore(IEventBus modEventBus, ModContainer modContainer) {
		AWCoreItems.ITEMS.register(modEventBus);
		AWCoreCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

		modEventBus.addListener(this::commonSetup);

		LOG.info("Ancient Warfare Core initializing (NeoForge 1.21.1 port)");
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		LOG.info("Ancient Warfare Core common setup complete");
	}
}
