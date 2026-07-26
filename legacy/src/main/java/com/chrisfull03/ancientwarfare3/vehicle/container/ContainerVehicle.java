package com.chrisfull03.ancientwarfare3.vehicle.container;

import net.minecraft.entity.player.EntityPlayer;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.vehicle.entity.VehicleBase;

public class ContainerVehicle extends ContainerBase {
	public VehicleBase vehicle;

	public ContainerVehicle(EntityPlayer player, int entityId, int dummy1, int dummy2) {
		super(player);
		this.vehicle = (VehicleBase) player.world.getEntityByID(entityId);
	}
}
