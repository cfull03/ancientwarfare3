package com.chrisfull03.ancientwarfare3.vehicle.network;

import com.chrisfull03.ancientwarfare3.vehicle.entity.VehicleBase;

public class PacketPackCommand extends PacketVehicleBase {
	public PacketPackCommand() {}

	public PacketPackCommand(VehicleBase vehicle) {
		super(vehicle);
	}

	@Override
	public void execute() {
		vehicle.packVehicle();
	}
}
