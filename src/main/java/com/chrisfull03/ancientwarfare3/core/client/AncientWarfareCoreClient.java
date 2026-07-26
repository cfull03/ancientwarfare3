package com.chrisfull03.ancientwarfare3.core.client;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.gui.GuiBackpack;
import com.chrisfull03.ancientwarfare3.core.gui.GuiInfoTool;
import com.chrisfull03.ancientwarfare3.core.gui.GuiResearchBook;
import com.chrisfull03.ancientwarfare3.core.gui.crafting.GuiEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.gui.manual.GuiManual;
import com.chrisfull03.ancientwarfare3.core.gui.research.GuiResearchStation;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreMenus;
import com.chrisfull03.ancientwarfare3.core.input.InputHandler;
import com.chrisfull03.ancientwarfare3.core.manual.ManualContentRegistry;
import com.chrisfull03.ancientwarfare3.core.registry.RegistryLoader;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = AncientWarfareCore.MOD_ID, dist = Dist.CLIENT)
public class AncientWarfareCoreClient {
	public AncientWarfareCoreClient(IEventBus modEventBus, ModContainer container) {
		RegistryLoader.registerParser(new ManualContentRegistry.ManualContentParser());
		modEventBus.addListener(this::registerScreens);
		modEventBus.addListener(InputHandler::registerKeyMappings);
		NeoForge.EVENT_BUS.addListener(InputHandler::onClientTick);
		NeoForge.EVENT_BUS.addListener(InputHandler::onMouseScroll);
	}

	private void registerScreens(RegisterMenuScreensEvent event) {
		event.register(AWCoreMenus.RESEARCH_STATION.get(), GuiResearchStation::new);
		event.register(AWCoreMenus.ENGINEERING_STATION.get(), GuiEngineeringStation::new);
		event.register(AWCoreMenus.RESEARCH_BOOK.get(), GuiResearchBook::new);
		event.register(AWCoreMenus.BACKPACK.get(), GuiBackpack::new);
		event.register(AWCoreMenus.MANUAL.get(), GuiManual::new);
		event.register(AWCoreMenus.INFO_TOOL.get(), GuiInfoTool::new);
	}
}
