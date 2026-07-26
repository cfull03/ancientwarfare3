package com.chrisfull03.ancientwarfare3.core;

import codechicken.lib.CodeChickenLib;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent.OnConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.chrisfull03.ancientwarfare3.core.command.CommandResearch;
import com.chrisfull03.ancientwarfare3.core.command.CommandUtils;
import com.chrisfull03.ancientwarfare3.core.compat.CompatLoader;
import com.chrisfull03.ancientwarfare3.core.compat.ftb.FTBCompat;
import com.chrisfull03.ancientwarfare3.core.config.AWCoreStatics;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBackpack;
import com.chrisfull03.ancientwarfare3.core.container.ContainerEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.container.ContainerInfoTool;
import com.chrisfull03.ancientwarfare3.core.container.ContainerManual;
import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchBook;
import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchStation;
import com.chrisfull03.ancientwarfare3.core.crafting.AWCraftingManager;
import com.chrisfull03.ancientwarfare3.core.datafixes.AWDataFixes;
import com.chrisfull03.ancientwarfare3.core.entity.AWFakePlayer;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreItems;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreLoot;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.core.proxy.CommonProxyBase;
import com.chrisfull03.ancientwarfare3.core.registry.RegistryLoader;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(name = "Ancient Warfare Core", modid = AncientWarfareCore.MOD_ID, version = "@VERSION@", guiFactory = "com.chrisfull03.ancientwarfare3.core.gui.options.OptionsGuiFactory", dependencies = "required:forge@[0.000.000.001,);" + CodeChickenLib.MOD_VERSION_DEP)
public class AncientWarfareCore {
	public static final String MOD_ID = "ancientwarfare";

	public static final CreativeTabs TAB = new AWCoreTab();

	@Instance(value = AncientWarfareCore.MOD_ID)
	public static AncientWarfareCore instance;

	@SidedProxy(clientSide = "com.chrisfull03.ancientwarfare3.core.proxy.ClientProxy", serverSide = "com.chrisfull03.ancientwarfare3.core.proxy.CommonProxyBase")
	public static CommonProxyBase proxy;

	public static final Logger LOG = LogManager.getLogger(MOD_ID);

	public static AWCoreStatics statics;

	@EventHandler
	public void preInit(FMLPreInitializationEvent evt) {
		statics = new AWCoreStatics("AncientWarfare");

		NetworkHandler.INSTANCE.registerNetwork();

		MinecraftForge.EVENT_BUS.register(ResearchTracker.INSTANCE);
		MinecraftForge.EVENT_BUS.register(this);
		MinecraftForge.EVENT_BUS.register(this);

		NetworkHandler.registerContainer(NetworkHandler.GUI_CRAFTING, ContainerEngineeringStation.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_RESEARCH_STATION, ContainerResearchStation.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_BACKPACK, ContainerBackpack.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_RESEARCH_BOOK, ContainerResearchBook.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_MANUAL, ContainerManual.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_INFO_TOOL, ContainerInfoTool.class);

		RegistryLoader.registerParser(new ResearchRegistry.ResearchParser());

		CompatLoader.registerCompat(new FTBCompat());

		proxy.preInit();
	}

	@EventHandler
	public void init(FMLInitializationEvent evt) {

		proxy.init();

		AWCoreItems.load();

		AWCraftingManager.registerIngredients();

		RegistryLoader.load();

		AWCraftingManager.loadRecipes();

		CompatLoader.init();

		AWDataFixes.registerDataFixes();

		AWCoreLoot.init();
	}

	@EventHandler
	public void postinit(FMLPostInitializationEvent evt) {
		statics.save();

		proxy.postInit();
	}

	@EventHandler
	public void serverStartingEvent(FMLServerStartingEvent evt) {
		evt.registerServerCommand(new CommandResearch());
		evt.registerServerCommand(new CommandUtils());
	}

	@SubscribeEvent
	public void configChangedEvent(OnConfigChangedEvent evt) {
		if (MOD_ID.equals(evt.getModID())) {
			statics.save();
		}
	}

	@SubscribeEvent
	public void createResearchRecipeRegistry(RegistryEvent.NewRegistry evt) {
		AWCraftingManager.init();
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onDimensionUnload(WorldEvent.Unload event) {
		if (event.getWorld() instanceof WorldServer)
			AWFakePlayer.onWorldUnload();
	}
}
