package com.chrisfull03.ancientwarfare3.automation.init;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry.ObjectHolder;
import net.minecraftforge.registries.IForgeRegistry;
import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import com.chrisfull03.ancientwarfare3.automation.block.BlockAutoCrafting;
import com.chrisfull03.ancientwarfare3.automation.block.BlockChunkLoaderDeluxe;
import com.chrisfull03.ancientwarfare3.automation.block.BlockChunkLoaderSimple;
import com.chrisfull03.ancientwarfare3.automation.block.BlockFlywheelController;
import com.chrisfull03.ancientwarfare3.automation.block.BlockFlywheelStorage;
import com.chrisfull03.ancientwarfare3.automation.block.BlockHandCrankedGenerator;
import com.chrisfull03.ancientwarfare3.automation.block.BlockMailbox;
import com.chrisfull03.ancientwarfare3.automation.block.BlockStirlingGenerator;
import com.chrisfull03.ancientwarfare3.automation.block.BlockTorqueDistributor;
import com.chrisfull03.ancientwarfare3.automation.block.BlockTorqueGenerator;
import com.chrisfull03.ancientwarfare3.automation.block.BlockTorqueJunction;
import com.chrisfull03.ancientwarfare3.automation.block.BlockTorqueTransport;
import com.chrisfull03.ancientwarfare3.automation.block.BlockTorqueTransportShaft;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWarehouseCraftingStation;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWarehouseInterface;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWarehouseStockLinker;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWarehouseStockViewer;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWarehouseStorage;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWaterwheelGenerator;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWindmillBlade;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWindmillGenerator;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWorksiteBase;
import com.chrisfull03.ancientwarfare3.automation.item.ItemBlockTorqueTile;
import com.chrisfull03.ancientwarfare3.automation.item.ItemBlockWarehouseStockLinker;
import com.chrisfull03.ancientwarfare3.automation.item.ItemBlockWarehouseStorage;
import com.chrisfull03.ancientwarfare3.automation.item.ItemBlockWorksiteStatic;
import com.chrisfull03.ancientwarfare3.automation.tile.TileChunkLoaderDeluxe;
import com.chrisfull03.ancientwarfare3.automation.tile.TileChunkLoaderSimple;
import com.chrisfull03.ancientwarfare3.automation.tile.TileMailbox;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileConduitHeavy;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileConduitLight;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileConduitMedium;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileDistributorHeavy;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileDistributorLight;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileDistributorMedium;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileFlywheelControllerHeavy;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileFlywheelControllerLight;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileFlywheelControllerMedium;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileHandCrankedGenerator;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileStirlingGenerator;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaftHeavy;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaftLight;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaftMedium;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileWaterwheelGenerator;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileWindmillController;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.multiblock.TileFlywheelStorage;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.multiblock.TileWindmillBlade;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouse;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseCraftingStation;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseInterface;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseStockLinker;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseStockViewer;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseStorage;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseStorageLarge;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseStorageMedium;
import com.chrisfull03.ancientwarfare3.automation.tile.worksite.TileAutoCrafting;
import com.chrisfull03.ancientwarfare3.automation.tile.worksite.WorkSiteAnimalFarm;
import com.chrisfull03.ancientwarfare3.automation.tile.worksite.WorkSiteFishFarm;
import com.chrisfull03.ancientwarfare3.automation.tile.worksite.WorkSiteQuarry;
import com.chrisfull03.ancientwarfare3.automation.tile.worksite.cropfarm.WorkSiteCropFarm;
import com.chrisfull03.ancientwarfare3.automation.tile.worksite.fruitfarm.WorkSiteFruitFarm;
import com.chrisfull03.ancientwarfare3.automation.tile.worksite.treefarm.WorkSiteTreeFarm;
import com.chrisfull03.ancientwarfare3.core.item.ItemBlockMeta;
import com.chrisfull03.ancientwarfare3.core.item.ItemBlockOwnedRotatable;
import com.chrisfull03.ancientwarfare3.core.item.ItemBlockRotatableMetaTile;
import com.chrisfull03.ancientwarfare3.core.util.InjectionTools;

@SuppressWarnings("WeakerAccess") //the fields need to be public for ObjectHolder annotation to work
@ObjectHolder(AncientWarfareAutomation.MOD_ID)
@Mod.EventBusSubscriber(modid = AncientWarfareAutomation.MOD_ID)
public class AWAutomationBlocks {
	private AWAutomationBlocks() {}

	public static final BlockWorksiteBase QUARRY = InjectionTools.nullValue();
	public static final BlockWorksiteBase CROP_FARM = InjectionTools.nullValue();
	public static final BlockWorksiteBase FRUIT_FARM = InjectionTools.nullValue();
	public static final BlockWorksiteBase TREE_FARM = InjectionTools.nullValue();
	public static final BlockWorksiteBase ANIMAL_FARM = InjectionTools.nullValue();
	public static final BlockWorksiteBase FISH_FARM = InjectionTools.nullValue();
	public static final BlockAutoCrafting AUTO_CRAFTING = InjectionTools.nullValue();
	public static final BlockWorksiteBase WAREHOUSE_CONTROL = InjectionTools.nullValue();
	public static final BlockWarehouseStorage WAREHOUSE_STORAGE = InjectionTools.nullValue();
	public static final BlockWarehouseInterface WAREHOUSE_INTERFACE = InjectionTools.nullValue();
	public static final BlockWarehouseCraftingStation WAREHOUSE_CRAFTING = InjectionTools.nullValue();
	public static final BlockWarehouseStockViewer WAREHOUSE_STOCK_VIEWER = InjectionTools.nullValue();
	public static final BlockWarehouseStockLinker WAREHOUSE_STOCK_LINKER = InjectionTools.nullValue();
	public static final BlockMailbox MAILBOX = InjectionTools.nullValue();

	public static final BlockFlywheelController FLYWHEEL_CONTROLLER = InjectionTools.nullValue();
	public static final BlockFlywheelStorage FLYWHEEL_STORAGE = InjectionTools.nullValue();
	public static final BlockTorqueTransport TORQUE_JUNCTION = InjectionTools.nullValue();
	public static final BlockTorqueTransportShaft TORQUE_SHAFT = InjectionTools.nullValue();
	public static final BlockTorqueDistributor TORQUE_DISTRIBUTOR = InjectionTools.nullValue();
	public static final BlockHandCrankedGenerator HAND_CRANKED_GENERATOR = InjectionTools.nullValue();
	public static final BlockTorqueGenerator STIRLING_GENERATOR = InjectionTools.nullValue();
	public static final BlockTorqueGenerator WATERWHEEL_GENERATOR = InjectionTools.nullValue();
	public static final BlockWindmillBlade WINDMILL_BLADE = InjectionTools.nullValue();
	public static final BlockWindmillGenerator WINDMILL_GENERATOR = InjectionTools.nullValue();
	public static final BlockChunkLoaderSimple CHUNK_LOADER_SIMPLE = InjectionTools.nullValue();
	public static final BlockChunkLoaderDeluxe CHUNK_LOADER_DELUXE = InjectionTools.nullValue();

	@SuppressWarnings("ConstantConditions")
	@SubscribeEvent
	public static void registerItemBlocks(RegistryEvent.Register<Item> event) {
		IForgeRegistry<Item> registry = event.getRegistry();

		registry.register(new ItemBlockWorksiteStatic(QUARRY));
		registry.register(new ItemBlockWorksiteStatic(TREE_FARM));
		registry.register(new ItemBlockWorksiteStatic(CROP_FARM));
		registry.register(new ItemBlockWorksiteStatic(FRUIT_FARM));
		registry.register(new ItemBlockWorksiteStatic(ANIMAL_FARM));
		registry.register(new ItemBlockWorksiteStatic(FISH_FARM));
		registry.register(new ItemBlockWorksiteStatic(WAREHOUSE_CONTROL));
		registry.register(new ItemBlockWarehouseStorage(WAREHOUSE_STORAGE));
		registry.register(new ItemBlock(WAREHOUSE_INTERFACE).setRegistryName(WAREHOUSE_INTERFACE.getRegistryName()));
		registry.register(new ItemBlock(WAREHOUSE_CRAFTING).setRegistryName(WAREHOUSE_CRAFTING.getRegistryName()));
		registry.register(new ItemBlockOwnedRotatable(WAREHOUSE_STOCK_VIEWER));
		registry.register(new ItemBlockWarehouseStockLinker(WAREHOUSE_STOCK_LINKER));
		registry.register(new ItemBlockRotatableMetaTile(AUTO_CRAFTING));
		registry.register(new ItemBlockOwnedRotatable(MAILBOX));

		registry.register(new ItemBlockTorqueTile(FLYWHEEL_CONTROLLER));
		registry.register(new ItemBlockMeta(FLYWHEEL_STORAGE));
		registry.register(new ItemBlockTorqueTile(TORQUE_JUNCTION));
		registry.register(new ItemBlockTorqueTile(TORQUE_SHAFT));
		registry.register(new ItemBlockTorqueTile(TORQUE_DISTRIBUTOR));
		registry.register(new ItemBlockTorqueTile(STIRLING_GENERATOR));
		registry.register(new ItemBlockTorqueTile(WATERWHEEL_GENERATOR));
		registry.register(new ItemBlockTorqueTile(HAND_CRANKED_GENERATOR));
		registry.register(new ItemBlock(WINDMILL_BLADE).setRegistryName(WINDMILL_BLADE.getRegistryName()));
		registry.register(new ItemBlockTorqueTile(WINDMILL_GENERATOR));

		registry.register(new ItemBlock(CHUNK_LOADER_SIMPLE).setRegistryName(CHUNK_LOADER_SIMPLE.getRegistryName()));
		registry.register(new ItemBlock(CHUNK_LOADER_DELUXE).setRegistryName(CHUNK_LOADER_DELUXE.getRegistryName()));
	}

	@SubscribeEvent
	public static void register(RegistryEvent.Register<Block> event) {
		IForgeRegistry<Block> registry = event.getRegistry();

		registry.register(new BlockWorksiteBase("quarry").setTileFactory(WorkSiteQuarry::new));
		registerTile(WorkSiteQuarry.class, "quarry_tile");

		registry.register(new BlockWorksiteBase("tree_farm").setTileFactory(WorkSiteTreeFarm::new));
		registerTile(WorkSiteTreeFarm.class, "forestry_tile");

		registry.register(new BlockWorksiteBase("crop_farm").setTileFactory(WorkSiteCropFarm::new));
		registerTile(WorkSiteCropFarm.class, "crop_farm_tile");

		registry.register(new BlockWorksiteBase("fruit_farm").setTileFactory(WorkSiteFruitFarm::new));
		registerTile(WorkSiteFruitFarm.class, "fruit_farm_tile");

		registry.register(new BlockWorksiteBase("animal_farm").setTileFactory(WorkSiteAnimalFarm::new));
		registerTile(WorkSiteAnimalFarm.class, "animal_farm_tile");

		registry.register(new BlockWorksiteBase("fish_farm").setTileFactory(WorkSiteFishFarm::new));
		registerTile(WorkSiteFishFarm.class, "fish_farm_tile");

		registry.register(new BlockWorksiteBase("warehouse_control").setTileFactory(TileWarehouse::new));
		registerTile(TileWarehouse.class, "warehouse_control_tile");

		registry.register(new BlockWarehouseStorage("warehouse_storage"));
		registerTile(TileWarehouseStorageMedium.class, "warehouse_storage_medium_tile");
		registerTile(TileWarehouseStorage.class, "warehouse_storage_small_tile");
		registerTile(TileWarehouseStorageLarge.class, "warehouse_storage_large_tile");

		registry.register(new BlockWarehouseInterface("warehouse_interface"));
		registerTile(TileWarehouseInterface.class, "warehouse_interface_tile");

		registry.register(new BlockWarehouseCraftingStation("warehouse_crafting"));
		registerTile(TileWarehouseCraftingStation.class, "warehouse_crafting_tile");

		registry.register(new BlockWarehouseStockViewer("warehouse_stock_viewer"));
		registerTile(TileWarehouseStockViewer.class, "warehouse_stock_viewer_tile");

		registry.register(new BlockWarehouseStockLinker("warehouse_stock_linker"));
		registerTile(TileWarehouseStockLinker.class, "warehouse_stock_linker_tile");

		registry.register(new BlockAutoCrafting("auto_crafting"));
		registerTile(TileAutoCrafting.class, "auto_crafting_tile");

		registry.register(new BlockMailbox("mailbox"));
		registerTile(TileMailbox.class, "mailbox_tile");

		registry.register(new BlockFlywheelController("flywheel_controller"));
		registerTile(TileFlywheelControllerLight.class, "flywheel_light_tile");
		registerTile(TileFlywheelControllerMedium.class, "flywheel_medium_tile");
		registerTile(TileFlywheelControllerHeavy.class, "flywheel_large_tile");

		registry.register(new BlockFlywheelStorage("flywheel_storage"));
		registerTile(TileFlywheelStorage.class, "flywheel_storage_tile");

		registry.register(new BlockTorqueJunction("torque_junction"));
		registerTile(TileConduitLight.class, "torque_junction_light_tile");
		registerTile(TileConduitMedium.class, "torque_junction_medium_tile");
		registerTile(TileConduitHeavy.class, "torque_junction_heavy_tile");

		registry.register(new BlockTorqueTransportShaft("torque_shaft"));
		registerTile(TileTorqueShaftLight.class, "torque_shaft_light_tile");
		registerTile(TileTorqueShaftMedium.class, "torque_shaft_medium_tile");
		registerTile(TileTorqueShaftHeavy.class, "torque_shaft_heavy_tile");

		registry.register(new BlockTorqueDistributor("torque_distributor"));
		registerTile(TileDistributorLight.class, "torque_distributor_light_tile");
		registerTile(TileDistributorMedium.class, "torque_distributor_medium_tile");
		registerTile(TileDistributorHeavy.class, "torque_distributor_heavy_tile");

		registry.register(new BlockStirlingGenerator("stirling_generator"));
		registerTile(TileStirlingGenerator.class, "stirling_generator_tile");

		registry.register(new BlockWaterwheelGenerator("waterwheel_generator"));
		registerTile(TileWaterwheelGenerator.class, "waterwheel_generator_tile");

		registry.register(new BlockHandCrankedGenerator("hand_cranked_generator"));
		registerTile(TileHandCrankedGenerator.class, "hand_cranked_generator_tile");

		registry.register(new BlockWindmillBlade("windmill_blade"));
		registerTile(TileWindmillBlade.class, "windmill_blade_tile");

		registry.register(new BlockWindmillGenerator("windmill_generator"));
		registerTile(TileWindmillController.class, "windmill_generator_tile");

		registry.register(new BlockChunkLoaderSimple("chunk_loader_simple"));
		registerTile(TileChunkLoaderSimple.class, "chunk_loader_simple_tile");

		registry.register(new BlockChunkLoaderDeluxe("chunk_loader_deluxe"));
		registerTile(TileChunkLoaderDeluxe.class, "chunk_loader_deluxe_tile");
	}

	private static void registerTile(Class<? extends TileEntity> teClass, String teId) {
		GameRegistry.registerTileEntity(teClass, new ResourceLocation(AncientWarfareAutomation.MOD_ID, teId));
	}
}
