package com.chrisfull03.ancientwarfare3.core;

import com.chrisfull03.ancientwarfare3.core.command.CommandResearch;
import com.chrisfull03.ancientwarfare3.core.command.CommandUtils;
import com.chrisfull03.ancientwarfare3.core.config.AWCoreConfig;
import com.chrisfull03.ancientwarfare3.core.crafting.AWCoreIngredientTypes;
import com.chrisfull03.ancientwarfare3.core.crafting.AWCraftingManager;
import com.chrisfull03.ancientwarfare3.core.crafting.ResearchRecipeLoader;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreBlockEntities;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreBlocks;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreCreativeTabs;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreDataComponents;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreItems;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreLoot;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreMenus;
import com.chrisfull03.ancientwarfare3.core.inventory.ItemHandlerBackpack;
import com.chrisfull03.ancientwarfare3.core.network.AWNetwork;
import com.chrisfull03.ancientwarfare3.core.registry.RegistryLoader;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;

/**
 * Ancient Warfare Core — NeoForge 1.21.1 entrypoint.
 * Ported from Forge 1.12.2 Ancient Warfare 2 Core.
 */
@Mod(AncientWarfareCore.MOD_ID)
public class AncientWarfareCore {
	public static final String MOD_ID = "ancientwarfare";
	public static final Logger LOG = LogUtils.getLogger();

	public AncientWarfareCore(IEventBus modEventBus, ModContainer modContainer) {
		modContainer.registerConfig(ModConfig.Type.COMMON, AWCoreConfig.SPEC, "ancientwarfare/AncientWarfare.toml");

		AWCoreBlocks.BLOCKS.register(modEventBus);
		AWCoreItems.ITEMS.register(modEventBus);
		AWCoreDataComponents.DATA_COMPONENTS.register(modEventBus);
		AWCoreBlockEntities.BLOCK_ENTITIES.register(modEventBus);
		AWCoreMenus.MENUS.register(modEventBus);
		AWCoreCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
		AWCoreIngredientTypes.INGREDIENT_TYPES.register(modEventBus);

		modEventBus.addListener(this::commonSetup);
		modEventBus.addListener(this::registerCapabilities);
		modEventBus.addListener(AWNetwork::register);
		NeoForge.EVENT_BUS.register(ResearchTracker.INSTANCE);
		NeoForge.EVENT_BUS.register(AWCoreLoot.class);
		NeoForge.EVENT_BUS.addListener(this::registerCommands);

		RegistryLoader.registerParser(new ResearchRegistry.ResearchParser());

		LOG.info("Ancient Warfare Core initializing (NeoForge 1.21.1 port)");
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			ResearchRegistry.clear();
			RegistryLoader.load();
			LOG.info("Loaded {} research goals", ResearchRegistry.getAllResearchGoals().size());
			AWCraftingManager.clearResearchRecipes();
			ResearchRecipeLoader.load();
			LOG.info("Loaded {} research crafting recipes", AWCraftingManager.getRecipes().size());
		});
	}

	private void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerItem(
				Capabilities.ItemHandler.ITEM,
				(stack, ctx) -> new ItemHandlerBackpack(stack),
				AWCoreItems.BACKPACK.get());
	}

	private void registerCommands(RegisterCommandsEvent event) {
		CommandResearch.register(event.getDispatcher());
		CommandUtils.register(event.getDispatcher());
	}
}
