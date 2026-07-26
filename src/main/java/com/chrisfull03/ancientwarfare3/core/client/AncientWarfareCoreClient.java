package com.chrisfull03.ancientwarfare3.core.client;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.gui.GuiBackpack;
import com.chrisfull03.ancientwarfare3.core.gui.GuiResearchBook;
import com.chrisfull03.ancientwarfare3.core.gui.crafting.GuiEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.gui.research.GuiResearchStation;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = AncientWarfareCore.MOD_ID, dist = Dist.CLIENT)
public class AncientWarfareCoreClient {
	public AncientWarfareCoreClient(IEventBus modEventBus, ModContainer container) {
		modEventBus.addListener(this::registerScreens);
	}

	private void registerScreens(RegisterMenuScreensEvent event) {
		event.register(AWCoreMenus.RESEARCH_STATION.get(), GuiResearchStation::new);
		event.register(AWCoreMenus.ENGINEERING_STATION.get(), GuiEngineeringStation::new);
		event.register(AWCoreMenus.RESEARCH_BOOK.get(), GuiResearchBook::new);
		event.register(AWCoreMenus.BACKPACK.get(), GuiBackpack::new);
	}
}
