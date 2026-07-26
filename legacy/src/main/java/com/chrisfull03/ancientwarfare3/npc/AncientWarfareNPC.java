package com.chrisfull03.ancientwarfare3.npc;

import net.minecraft.world.storage.loot.properties.EntityPropertyManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent.OnConfigChangedEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.compat.CompatLoader;
import com.chrisfull03.ancientwarfare3.core.gamedata.AWGameData;
import com.chrisfull03.ancientwarfare3.core.gamedata.WorldData;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.core.network.PacketBase;
import com.chrisfull03.ancientwarfare3.core.registry.RegistryLoader;
import com.chrisfull03.ancientwarfare3.npc.command.*;
import com.chrisfull03.ancientwarfare3.npc.compat.EpicSiegeCompat;
import com.chrisfull03.ancientwarfare3.npc.compat.TwilightForestCompat;
import com.chrisfull03.ancientwarfare3.npc.compat.ebwizardry.EBWizardryCompat;
import com.chrisfull03.ancientwarfare3.npc.config.AWNPCStatics;
import com.chrisfull03.ancientwarfare3.npc.container.*;
import com.chrisfull03.ancientwarfare3.npc.raid.CommandStartRaid;
import com.chrisfull03.ancientwarfare3.npc.raid.RaidManager;
import com.chrisfull03.ancientwarfare3.npc.raid.reinforcements.ReinforcementReturnHandler;
import com.chrisfull03.ancientwarfare3.npc.registry.NPCDialogue;
import com.chrisfull03.ancientwarfare3.npc.entity.faction.attributes.EntityVehicleProperty;
import com.chrisfull03.ancientwarfare3.npc.faction.FactionTracker;
import com.chrisfull03.ancientwarfare3.npc.init.AWNPCEntities;
import com.chrisfull03.ancientwarfare3.npc.init.AWNPCItems;
import com.chrisfull03.ancientwarfare3.npc.network.PacketExtendedReachAttack;
import com.chrisfull03.ancientwarfare3.npc.network.PacketFactionUpdate;
import com.chrisfull03.ancientwarfare3.npc.network.PacketNpcCommand;
import com.chrisfull03.ancientwarfare3.npc.network.PacketTeamMembershipUpdate;
import com.chrisfull03.ancientwarfare3.npc.network.PacketTeamStandingUpdate;
import com.chrisfull03.ancientwarfare3.npc.network.PacketTeamStandingsUpdate;
import com.chrisfull03.ancientwarfare3.npc.proxy.NpcCommonProxy;
import com.chrisfull03.ancientwarfare3.npc.registry.FactionRegistry;
import com.chrisfull03.ancientwarfare3.npc.registry.FactionTradeListRegistry;
import com.chrisfull03.ancientwarfare3.npc.registry.NpcDefaultsRegistry;
import com.chrisfull03.ancientwarfare3.npc.registry.TargetRegistry;
import com.chrisfull03.ancientwarfare3.npc.trade.TradeCaravanEventHandler;
import com.chrisfull03.ancientwarfare3.structure.network.PacketStructureEntry;
import com.chrisfull03.ancientwarfare3.npc.raid.reinforcements.ReinforcementManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Supplier;

@Mod(name = "Ancient Warfare NPCs", modid = AncientWarfareNPC.MOD_ID, version = "@VERSION@", dependencies = "required-after:ancientwarfare")

public class AncientWarfareNPC {
	public static final String MOD_ID = "ancientwarfarenpc";
	public static final String MOD_PREFIX = MOD_ID + ":";

	public static final AWNPCTab TAB = new AWNPCTab();

	@Instance(value = MOD_ID)
	public static AncientWarfareNPC instance;

	@SidedProxy(clientSide = "com.chrisfull03.ancientwarfare3.npc.proxy.NpcClientProxy", serverSide = "com.chrisfull03.ancientwarfare3.npc.proxy.NpcCommonProxy")
	public static NpcCommonProxy proxy;

	public static final Logger LOG = LogManager.getLogger(MOD_ID);
	public static AWNPCStatics statics;

	@EventHandler
	public void preInit(FMLPreInitializationEvent evt) {
		statics = new AWNPCStatics("AncientWarfareNpc");

		EntityPropertyManager.registerProperty(new EntityVehicleProperty.Serializer());
		proxy.preInit();

		MinecraftForge.EVENT_BUS.register(this);
		MinecraftForge.EVENT_BUS.register(com.chrisfull03.ancientwarfare3.npc.event.EventHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(new ReinforcementReturnHandler());
        MinecraftForge.EVENT_BUS.register(new RaidManager());
        MinecraftForge.EVENT_BUS.register(new TradeCaravanEventHandler());


        NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_INVENTORY, ContainerNpcInventory.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_WORK_ORDER, ContainerWorkOrder.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_UPKEEP_ORDER, ContainerUpkeepOrder.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_COMBAT_ORDER, ContainerCombatOrder.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_FACTION_TRADE_SETUP, ContainerNpcFactionTradeSetup.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_FACTION_TRADE_VIEW, ContainerNpcFactionTradeView.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_ROUTING_ORDER, ContainerRoutingOrder.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_TOWN_HALL, ContainerTownHall.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_BARD, ContainerNpcBard.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_CREATIVE, ContainerNpcCreativeControls.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_TRADE_ORDER, ContainerTradeOrder.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_PLAYER_OWNED_TRADE, ContainerNpcPlayerOwnedTrade.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_FACTION_BARD, ContainerNpcFactionBard.class);




        /* optional dependency for EBWizardry spell casters
		 * References to the EBWizardry specific class can only be here, to avoid class loading if the mod is no present.
		 * Any reference outside of the lambdas will crash the game if EBWizardry is not present */
		Supplier<Runnable> registerWizardrySpellcaster = () -> () -> {
			NetworkHandler.registerContainer(NetworkHandler.GUI_NPC_FACTION_SPELLCASTER_WIZARDRY, ContainerNpcFactionSpellcasterWizardry.class);
		};

		if (Loader.isModLoaded("ebwizardry")) {
			registerWizardrySpellcaster.get().run();
		}

		PacketBase.registerPacketType(NetworkHandler.PACKET_NPC_COMMAND, PacketNpcCommand.class, PacketNpcCommand::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_FACTION_UPDATE, PacketFactionUpdate.class, PacketFactionUpdate::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_EXTENDED_REACH_ATTACK, PacketExtendedReachAttack.class, PacketExtendedReachAttack::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_STRUCTURE_ENTRY, PacketStructureEntry.class, PacketStructureEntry::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_TEAM_MEMBERSHIP_UPDATE, PacketTeamMembershipUpdate.class, PacketTeamMembershipUpdate::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_TEAM_STANDINGS_UPDATE, PacketTeamStandingsUpdate.class, PacketTeamStandingsUpdate::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_TEAM_STANDING_UPDATE, PacketTeamStandingUpdate.class, PacketTeamStandingUpdate::new);

		CompatLoader.registerCompat(new EpicSiegeCompat());
		CompatLoader.registerCompat(new TwilightForestCompat());
		CompatLoader.registerCompat(new EBWizardryCompat());

		RegistryLoader.registerParser(new FactionRegistry.FactionParser());
		RegistryLoader.registerParser(new TargetRegistry.TargetListParser());
		RegistryLoader.registerParser(new NpcDefaultsRegistry.FactionNpcDefaultsParser());
		RegistryLoader.registerParser(new NpcDefaultsRegistry.OwnedNpcDefaultsParser());
		RegistryLoader.registerParser(new FactionTradeListRegistry.Parser());
		RegistryLoader.registerParser(new NPCDialogue.Parser());
	}

	@EventHandler
	public void init(FMLInitializationEvent evt) {
		proxy.init();
	}

	@EventHandler
	public void postInit(FMLPostInitializationEvent evt) {
		proxy.loadSkins();
		AWNPCEntities.loadNpcSubtypeEquipment();
		MinecraftForge.EVENT_BUS.register(FactionTracker.INSTANCE);

		statics.save();

		AWNPCItems.addFactionBlocks();
	}

	@SubscribeEvent
	public void onConfigChanged(OnConfigChangedEvent evt) {
		if (AncientWarfareCore.MOD_ID.equals(evt.getModID())) {
			statics.save();
		}
	}

	@EventHandler
	public void serverStart(FMLServerStartingEvent evt) {
		evt.registerServerCommand(new CommandFaction());
		evt.registerServerCommand(new CommandTeams());
		evt.registerServerCommand(new CommandDebugAI());
        evt.registerServerCommand(new CommandStartRaid());
        evt.registerServerCommand(new CommandReinforce());
        evt.registerServerCommand(new CommandSpawnTradeCaravan());
	}

	@SubscribeEvent
	public void worldLoaded(WorldEvent.Load evt) {
		if (!evt.getWorld().isRemote) {
			WorldData d = AWGameData.INSTANCE.getPerWorldData(evt.getWorld(), WorldData.class);
			if (d != null) {
				AWNPCStatics.npcAIDebugMode = d.get("NpcAIDebugMode");
			}
		}
	}

}
