package com.chrisfull03.ancientwarfare3.structure;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.core.network.PacketBase;
import com.chrisfull03.ancientwarfare3.core.registry.RegistryLoader;
import com.chrisfull03.ancientwarfare3.structure.command.CommandStructure;
import com.chrisfull03.ancientwarfare3.structure.config.AWStructureStatics;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerDraftingStation;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerGateControl;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerLootBasket;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerLootChestPlacer;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerSoundBlock;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerSpawnerAdvanced;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerSpawnerAdvancedBlock;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerSpawnerAdvancedInventoryBlock;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerSpawnerAdvancedInventoryItem;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerStake;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerStatue;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerStructureScanner;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerStructureSelection;
import com.chrisfull03.ancientwarfare3.structure.container.ContainerTownSelection;
import com.chrisfull03.ancientwarfare3.structure.datafixes.LootSettingsPotionRegistryNameFixer;
import com.chrisfull03.ancientwarfare3.structure.datafixes.TileLootFixer;
import com.chrisfull03.ancientwarfare3.structure.datafixes.WoodenCoffinFixer;
import com.chrisfull03.ancientwarfare3.structure.entity.EntityGate;
import com.chrisfull03.ancientwarfare3.structure.entity.EntitySeat;
import com.chrisfull03.ancientwarfare3.structure.event.OneShotEntityDespawnListener;
import com.chrisfull03.ancientwarfare3.structure.network.PacketHighlightBlock;
import com.chrisfull03.ancientwarfare3.structure.network.PacketShowBoundingBoxes;
import com.chrisfull03.ancientwarfare3.structure.network.PacketSoundBlockPlayerSpecValues;
import com.chrisfull03.ancientwarfare3.structure.network.PacketStructure;
import com.chrisfull03.ancientwarfare3.structure.network.PacketStructureRemove;
import com.chrisfull03.ancientwarfare3.structure.proxy.CommonProxyStructure;
import com.chrisfull03.ancientwarfare3.structure.registry.BiomeGroupRegistry;
import com.chrisfull03.ancientwarfare3.structure.registry.EntitySpawnNBTRegistry;
import com.chrisfull03.ancientwarfare3.structure.registry.StructureBlockRegistry;
import com.chrisfull03.ancientwarfare3.structure.registry.TerritorySettingRegistry;
import com.chrisfull03.ancientwarfare3.structure.template.StructurePluginManager;
import com.chrisfull03.ancientwarfare3.structure.template.StructureTemplateManager;
import com.chrisfull03.ancientwarfare3.structure.template.WorldGenStructureManager;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.DataFixManager;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.BlockMetaToBlockStateFixer;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.EntityEquipmentFixer;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.EntityPositionToNBTFixer;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.EntityRuleNameFixer;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.FactionExpansionFixer;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.RuleNameConsolidationFixer;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.json.JsonSimplificationFixer;
import com.chrisfull03.ancientwarfare3.structure.template.load.TemplateLoader;
import com.chrisfull03.ancientwarfare3.structure.town.WorldTownGenerator;
import com.chrisfull03.ancientwarfare3.structure.util.CapabilityRespawnData;
import com.chrisfull03.ancientwarfare3.structure.worldgen.CapabilityTerritoryData;
import com.chrisfull03.ancientwarfare3.structure.worldgen.WorldGenTickHandler;
import com.chrisfull03.ancientwarfare3.structure.worldgen.WorldStructureGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(name = "Ancient Warfare Structures", modid = AncientWarfareStructure.MOD_ID, version = "@VERSION@", dependencies = "required-after:ancientwarfare")
public class AncientWarfareStructure {
	public static final String MOD_ID = "ancientwarfarestructure";

	public static final CreativeTabs TAB = new AWStructureTab();

	public static final Logger LOG = LogManager.getLogger(MOD_ID);

	@SidedProxy(clientSide = "com.chrisfull03.ancientwarfare3.structure.proxy.ClientProxyStructure", serverSide = "com.chrisfull03.ancientwarfare3.structure.proxy.CommonProxyStructure")
	@SuppressWarnings("squid:S1444")
	public static CommonProxyStructure proxy;

	private AWStructureStatics statics;

	@SuppressWarnings("unused")
	@EventHandler
	public void preInit(FMLPreInitializationEvent evt) {
		statics = new AWStructureStatics("AncientWarfareStructures");

		MinecraftForge.EVENT_BUS.register(this);
		MinecraftForge.EVENT_BUS.register(com.chrisfull03.ancientwarfare3.structure.event.EventHandler.INSTANCE);

		if (AWStructureStatics.enableWorldGen) {
			MinecraftForge.EVENT_BUS.register(WorldGenTickHandler.INSTANCE);
			if (AWStructureStatics.enableStructureGeneration) {
				GameRegistry.registerWorldGenerator(WorldStructureGenerator.INSTANCE, 1);
			}
			if (AWStructureStatics.enableTownGeneration) {
				GameRegistry.registerWorldGenerator(WorldTownGenerator.INSTANCE, 2);
			}
		}
		EntityRegistry.registerModEntity(new ResourceLocation(AncientWarfareStructure.MOD_ID, "aw_gate"), EntityGate.class, "aw_gate", 0, this, 250, 200, false);
		EntityRegistry.registerModEntity(new ResourceLocation(AncientWarfareStructure.MOD_ID, "seat"), EntitySeat.class, "AWSeat", 1, this, 20, 10, false);

		PacketBase.registerPacketType(NetworkHandler.PACKET_STRUCTURE, PacketStructure.class, PacketStructure::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_STRUCTURE_REMOVE, PacketStructureRemove.class, PacketStructureRemove::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_SOUND_BLOCK_PLAYER_SPEC_VALUES, PacketSoundBlockPlayerSpecValues.class, PacketSoundBlockPlayerSpecValues::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_HIGHLIGHT_BLOCK, PacketHighlightBlock.class, PacketHighlightBlock::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_SHOW_BBS, PacketShowBoundingBoxes.class, PacketShowBoundingBoxes::new);
		NetworkHandler.registerContainer(NetworkHandler.GUI_SCANNER, ContainerStructureScanner.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_BUILDER, ContainerStructureSelection.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_TOWN_BUILDER, ContainerTownSelection.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_SPAWNER_ADVANCED, ContainerSpawnerAdvanced.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_SPAWNER_ADVANCED_BLOCK, ContainerSpawnerAdvancedBlock.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_SPAWNER_ADVANCED_INVENTORY, ContainerSpawnerAdvancedInventoryItem.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_SPAWNER_ADVANCED_BLOCK_INVENTORY, ContainerSpawnerAdvancedInventoryBlock.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_GATE_CONTROL, ContainerGateControl.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_GATE_CONTROL_CREATIVE, ContainerGateControl.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_DRAFTING_STATION, ContainerDraftingStation.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_SOUND_BLOCK, ContainerSoundBlock.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_LOOT_CHEST_PLACER, ContainerLootChestPlacer.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_LOOT_BASKET, ContainerLootBasket.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_STAKE, ContainerStake.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_STATUE, ContainerStatue.class);

		proxy.preInit();

		TemplateLoader.INSTANCE.initializeAndExportDefaults();

		RegistryLoader.registerParser(new EntitySpawnNBTRegistry.Parser());
		RegistryLoader.registerParser(new BiomeGroupRegistry.Parser());
		RegistryLoader.registerParser(new StructureBlockRegistry.Parser());
		RegistryLoader.registerParser(new TerritorySettingRegistry.Parser());

		CapabilityRespawnData.register();
		CapabilityTerritoryData.register();
	}

	@SuppressWarnings("unused")
	@EventHandler
	public void init(FMLInitializationEvent evt) {
		proxy.init();

		DataFixManager.registerRuleFixer(new FactionExpansionFixer());
		DataFixManager.registerRuleFixer(new JsonSimplificationFixer());
		DataFixManager.registerRuleFixer(new BlockMetaToBlockStateFixer());
		DataFixManager.registerRuleFixer(new EntityPositionToNBTFixer());
		DataFixManager.registerRuleFixer(new RuleNameConsolidationFixer());
		DataFixManager.registerRuleFixer(new EntityRuleNameFixer());
		DataFixManager.registerRuleFixer(new EntityEquipmentFixer());
		DataFixManager.registerRuleFixer(new TileLootFixer());
		DataFixManager.registerRuleFixer(new LootSettingsPotionRegistryNameFixer());
		DataFixManager.registerRuleFixer(new WoodenCoffinFixer());
	}

	@SuppressWarnings("unused")
	@EventHandler
	public void postInit(FMLPostInitializationEvent evt) {
		StructurePluginManager.INSTANCE.loadPlugins();
		WorldGenStructureManager.INSTANCE.loadBiomeList();
		TemplateLoader.INSTANCE.loadTemplates();
		statics.save();
		AWStructureStatics.logSkippableBlocksCoveredByMaterial();
	}

	@SuppressWarnings("unused")
	@SubscribeEvent
	public void onLogin(PlayerEvent.PlayerLoggedInEvent evt) {
		if (!evt.player.world.isRemote) {
			StructureTemplateManager.onPlayerConnect((EntityPlayerMP) evt.player);
		}
	}

	@SuppressWarnings("unused")
	@SubscribeEvent
	public void onEntityCapabilityAttach(AttachCapabilitiesEvent<Entity> event) {
		CapabilityRespawnData.onAttach(event);
	}

	@SuppressWarnings("unused")
	@SubscribeEvent
	public void onWorldCapabilityAttach(AttachCapabilitiesEvent<World> event) {
		CapabilityTerritoryData.onAttach(event);
	}

	@SuppressWarnings("unused")
	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event) {
		event.getWorld().addEventListener(OneShotEntityDespawnListener.INSTANCE);
	}

	@SuppressWarnings("unused")
	@EventHandler
	public void serverStart(FMLServerStartingEvent evt) {
		evt.registerServerCommand(new CommandStructure());
	}

	@SuppressWarnings("unused")
	@EventHandler
	public void serverStop(FMLServerStoppingEvent evt) {
		if (AWStructureStatics.enableWorldGen) {
			WorldGenTickHandler.INSTANCE.finalTick();
		}
	}

}
