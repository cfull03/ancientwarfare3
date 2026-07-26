package com.chrisfull03.ancientwarfare3.vehicle;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.core.network.PacketBase;
import com.chrisfull03.ancientwarfare3.vehicle.config.AWVehicleStatics;
import com.chrisfull03.ancientwarfare3.vehicle.container.ContainerVehicle;
import com.chrisfull03.ancientwarfare3.vehicle.container.ContainerVehicleInventory;
import com.chrisfull03.ancientwarfare3.vehicle.init.AWVehicleEntities;
import com.chrisfull03.ancientwarfare3.vehicle.network.PacketAimUpdate;
import com.chrisfull03.ancientwarfare3.vehicle.network.PacketAmmoSelect;
import com.chrisfull03.ancientwarfare3.vehicle.network.PacketAmmoUpdate;
import com.chrisfull03.ancientwarfare3.vehicle.network.PacketFireUpdate;
import com.chrisfull03.ancientwarfare3.vehicle.network.PacketPackCommand;
import com.chrisfull03.ancientwarfare3.vehicle.network.PacketSingleAmmoUpdate;
import com.chrisfull03.ancientwarfare3.vehicle.network.PacketTurretAnglesUpdate;
import com.chrisfull03.ancientwarfare3.vehicle.network.PacketUpgradeUpdate;
import com.chrisfull03.ancientwarfare3.vehicle.network.PacketVehicleInput;
import com.chrisfull03.ancientwarfare3.vehicle.network.PacketVehicleMove;
import com.chrisfull03.ancientwarfare3.vehicle.proxy.CommonProxy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(name = "Ancient Warfare Vehicles", modid = AncientWarfareVehicles.MOD_ID, version = "@VERSION@", dependencies = "required-after:ancientwarfare")

public class AncientWarfareVehicles {
	public static final String MOD_ID = "ancientwarfarevehicle";

	public static final CreativeTabs TAB = new AWVehicleTab();

	@Instance(value = MOD_ID)
	public static AncientWarfareVehicles instance;

	@SidedProxy(clientSide = "com.chrisfull03.ancientwarfare3.vehicle.proxy.ClientProxy", serverSide = "com.chrisfull03.ancientwarfare3.vehicle.proxy.CommonProxy")
	public static CommonProxy proxy;

	public static AWVehicleStatics statics;

	public static final Logger LOG = LogManager.getLogger(MOD_ID);

	@EventHandler
	public void preInit(FMLPreInitializationEvent evt) {
		statics = new AWVehicleStatics("AncientWarfareVehicle");

		AWVehicleEntities.load();

		PacketBase.registerPacketType(NetworkHandler.PACKET_AIM_UPDATE, PacketAimUpdate.class, PacketAimUpdate::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_AMMO_SELECT, PacketAmmoSelect.class, PacketAmmoSelect::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_AMMO_UPDATE, PacketAmmoUpdate.class, PacketAmmoUpdate::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_FIRE_UPDATE, PacketFireUpdate.class, PacketFireUpdate::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_PACK_COMMAND, PacketPackCommand.class, PacketPackCommand::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_SINGLE_AMMO_UPDATE, PacketSingleAmmoUpdate.class, PacketSingleAmmoUpdate::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_TURRET_ANGLES_UPDATE, PacketTurretAnglesUpdate.class, PacketTurretAnglesUpdate::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_UPGRADE_UPDATE, PacketUpgradeUpdate.class, PacketUpgradeUpdate::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_VEHICLE_INPUT, PacketVehicleInput.class, PacketVehicleInput::new);
		PacketBase.registerPacketType(NetworkHandler.PACKET_VEHICLE_MOVE, PacketVehicleMove.class, PacketVehicleMove::new);

		NetworkHandler.registerContainer(NetworkHandler.GUI_VEHICLE_INVENTORY, ContainerVehicleInventory.class);
		NetworkHandler.registerContainer(NetworkHandler.GUI_VEHICLE_AMMO_SELECTION, ContainerVehicle.class);

		proxy.preInit();
	}

	@EventHandler
	public void init(FMLInitializationEvent evt) {
		proxy.init();

		statics.save();
	}
}
