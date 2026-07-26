package com.chrisfull03.ancientwarfare3.vehicle.proxy;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.vehicle.entity.VehicleBase;
import com.chrisfull03.ancientwarfare3.vehicle.gui.GuiVehicleAmmoSelection;
import com.chrisfull03.ancientwarfare3.vehicle.gui.GuiVehicleInventory;
import com.chrisfull03.ancientwarfare3.vehicle.gui.GuiVehicleStats;
import com.chrisfull03.ancientwarfare3.vehicle.input.VehicleInputHandler;
import com.chrisfull03.ancientwarfare3.vehicle.missiles.MissileBase;
import com.chrisfull03.ancientwarfare3.vehicle.render.RenderMissile;
import com.chrisfull03.ancientwarfare3.vehicle.render.RenderOverlay;
import com.chrisfull03.ancientwarfare3.vehicle.render.RenderOverlayAdvanced;
import com.chrisfull03.ancientwarfare3.vehicle.render.RenderVehicle;

@SuppressWarnings("unused")
@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {

	@Override
	public void preInit() {
		NetworkHandler.registerGui(NetworkHandler.GUI_VEHICLE_AMMO_SELECTION, GuiVehicleAmmoSelection.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_VEHICLE_INVENTORY, GuiVehicleInventory.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_VEHICLE_STATS, GuiVehicleStats.class);

		RenderingRegistry.registerEntityRenderingHandler(MissileBase.class, RenderMissile::new);
		RenderingRegistry.registerEntityRenderingHandler(VehicleBase.class, RenderVehicle::new);

		MinecraftForge.EVENT_BUS.register(new RenderOverlay());
		MinecraftForge.EVENT_BUS.register(new RenderOverlayAdvanced());
	}

	@Override
	public void init() {
		VehicleInputHandler.initKeyBindings();
	}
}
