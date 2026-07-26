package com.chrisfull03.ancientwarfare3.automation;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.event.ConfigChangedEvent.OnConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.chrisfull03.ancientwarfare3.automation.chunkloader.AWChunkLoader;
import com.chrisfull03.ancientwarfare3.automation.command.CommandWarehouse;
import com.chrisfull03.ancientwarfare3.automation.compat.agricraft.AgricraftCompat;
import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationStatics;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerChunkLoaderDeluxe;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerMailbox;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerStirlingGenerator;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWarehouseControl;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWarehouseCraftingStation;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWarehouseInterface;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWarehouseStockLinker;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWarehouseStockViewer;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWarehouseStorage;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteAnimalControl;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteAnimalFarm;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteAutoCrafting;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteBoundsAdjust;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteCropFarm;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteFishControl;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteFishFarm;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteFruitFarm;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteInventorySideSelection;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteQuarry;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteQuarryBounds;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteTreeFarm;
import com.chrisfull03.ancientwarfare3.automation.proxy.RFProxy;
import com.chrisfull03.ancientwarfare3.automation.registry.CropFarmRegistry;
import com.chrisfull03.ancientwarfare3.automation.registry.FruitFarmRegistry;
import com.chrisfull03.ancientwarfare3.automation.registry.TreeFarmRegistry;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.WarehouseDebugger;
import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.compat.CompatLoader;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.core.proxy.CommonProxyBase;
import com.chrisfull03.ancientwarfare3.core.registry.RegistryLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(name = "Ancient Warfare Automation", modid = AncientWarfareAutomation.MOD_ID, version = "@VERSION@", dependencies = "required-after:ancientwarfare;after:redstoneflux;after:buildcraftcore")
public class AncientWarfareAutomation {
	public static final String MOD_ID = "ancientwarfareautomation";

	@Instance(value = MOD_ID)
	public static AncientWarfareAutomation instance;

	@SidedProxy(clientSide = "com.chrisfull03.ancientwarfare3.automation.proxy.ClientProxyAutomation", serverSide = "com.chrisfull03.ancientwarfare3.core.proxy.CommonProxy")
	public static CommonProxyBase proxy;

	public static final CreativeTabs TAB = new AWAutomationTab();

	public static final Logger LOG = LogManager.getLogger(MOD_ID);

	public static AWAutomationStatics statics;

	@EventHandler
	public void preInit(FMLPreInitializationEvent evt) {
		RFProxy.loadInstance();

		statics = new AWAutomationStatics("AncientWarfareAutomation");

		proxy.preInit();

		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_INVENTORY_SIDE_ADJUST, ContainerWorksiteInventorySideSelection.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_ANIMAL_CONTROL, ContainerWorksiteAnimalControl.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_AUTO_CRAFT, ContainerWorksiteAutoCrafting.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_FISH_CONTROL, ContainerWorksiteFishControl.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_MAILBOX_INVENTORY, ContainerMailbox.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WAREHOUSE_CONTROL, ContainerWarehouseControl.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WAREHOUSE_STORAGE, ContainerWarehouseStorage.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WAREHOUSE_OUTPUT, ContainerWarehouseInterface.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WAREHOUSE_CRAFTING, ContainerWarehouseCraftingStation.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_QUARRY, ContainerWorksiteQuarry.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_QUARRY_BOUNDS, ContainerWorksiteQuarryBounds.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_TREE_FARM, ContainerWorksiteTreeFarm.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_CROP_FARM, ContainerWorksiteCropFarm.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_FRUIT_FARM, ContainerWorksiteFruitFarm.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_ANIMAL_FARM, ContainerWorksiteAnimalFarm.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_FISH_FARM, ContainerWorksiteFishFarm.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_STIRLING_GENERATOR, ContainerStirlingGenerator.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_CHUNK_LOADER_DELUXE, ContainerChunkLoaderDeluxe.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WAREHOUSE_STOCK, ContainerWarehouseStockViewer.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WAREHOUSE_STOCK_LINKER, ContainerWarehouseStockLinker.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_WORKSITE_BOUNDS, ContainerWorksiteBoundsAdjust.class);

		MinecraftForge.EVENT_BUS.register(this);
		MinecraftForge.EVENT_BUS.register(new WarehouseDebugger());

		ForgeChunkManager.setForcedChunkLoadingCallback(this, AWChunkLoader.INSTANCE);

		RegistryLoader.registerParser(new CropFarmRegistry.TillableParser());
		RegistryLoader.registerParser(new CropFarmRegistry.CropParser());
		RegistryLoader.registerParser(new CropFarmRegistry.SoilParser());
		RegistryLoader.registerParser(new FruitFarmRegistry.FruitParser());
		RegistryLoader.registerParser(new TreeFarmRegistry.PlantableParser());
		RegistryLoader.registerParser(new TreeFarmRegistry.SoilParser());
		RegistryLoader.registerParser(new TreeFarmRegistry.TreeScannerParser());

		CompatLoader.registerCompat(new AgricraftCompat());
	}

	@EventHandler
	public void init(FMLInitializationEvent evt) {
		proxy.init();

		statics.save();
	}

	@EventHandler
	public void serverStart(FMLServerStartingEvent evt) {
		evt.registerServerCommand(new CommandWarehouse());
	}

	@SubscribeEvent
	public void onConfigChanged(OnConfigChangedEvent evt) {
		if (AncientWarfareCore.MOD_ID.equals(evt.getModID())) {
			statics.save();
		}
	}
}
