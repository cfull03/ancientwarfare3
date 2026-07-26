package com.chrisfull03.ancientwarfare3.vehicle.network;

import com.chrisfull03.ancientwarfare3.vehicle.entity.VehicleBase;

public class PacketFireUpdate extends PacketVehicleBase {
	public PacketFireUpdate() {}

	public PacketFireUpdate(VehicleBase vehicle) {
		super(vehicle);
	}

	@Override
	public void execute() {
		vehicle.firingHelper.handleFireUpdate();
	}
}
