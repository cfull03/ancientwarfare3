package com.chrisfull03.ancientwarfare3.npc.entity.vehicle;

import com.chrisfull03.ancientwarfare3.vehicle.entity.VehicleBase;

import java.util.Optional;

public interface IVehicleUser {
	void resetTarget();

	Optional<VehicleBase> getVehicle();

	void setVehicle(VehicleBase vehicle);

	void resetVehicle();

	boolean isRidingVehicle();

	boolean canContinueRidingVehicle();

	Optional<ITarget> getTarget();
}
