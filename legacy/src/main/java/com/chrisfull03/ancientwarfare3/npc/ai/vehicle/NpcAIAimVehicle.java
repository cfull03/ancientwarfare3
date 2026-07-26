package com.chrisfull03.ancientwarfare3.npc.ai.vehicle;

import com.chrisfull03.ancientwarfare3.core.util.Trig;
import com.chrisfull03.ancientwarfare3.npc.ai.NpcAI;
import com.chrisfull03.ancientwarfare3.npc.entity.NpcBase;
import com.chrisfull03.ancientwarfare3.npc.entity.vehicle.ITarget;
import com.chrisfull03.ancientwarfare3.npc.entity.vehicle.IVehicleUser;
import com.chrisfull03.ancientwarfare3.vehicle.entity.VehicleBase;

public class NpcAIAimVehicle<T extends NpcBase & IVehicleUser> extends NpcAI<T> {
	public NpcAIAimVehicle(T npc) {
		super(npc);
	}

	@Override
	@SuppressWarnings("squid:S3655")
	public boolean shouldExecute() {
		return super.shouldExecute() && npc.getTarget().isPresent() && npc.canContinueRidingVehicle() && npc.isRidingVehicle()
				&& npc.getTarget().map(t -> !npc.getVehicle().map(v -> v.firingHelper.isAimedAt(t)).orElse(false)).orElse(false);
	}

	@Override
	@SuppressWarnings("squid:S3655")
	public void updateTask() {
		npc.getVehicle().ifPresent(vehicle -> npc.getTarget().ifPresent(target -> {
					if (turnVehicleIfYawDifferenceGreat(vehicle, target)) {
						return;
					}
					vehicle.moveHelper.setStrafeInput((byte) 0);
					vehicle.moveHelper.setForwardInput((byte) 0);
					vehicle.firingHelper.handleSoldierTargetInput(target.getX(), target.getY(), target.getZ());
				}
		));
	}

	@SuppressWarnings("squid:S1066")
	private boolean turnVehicleIfYawDifferenceGreat(VehicleBase vehicle, ITarget target) {
		float yawDiff = Trig.getAngleDiffSigned(vehicle.rotationYaw, vehicle.firingHelper.getAimYaw(target));

		if (!vehicle.vehicleType.canAdjustYaw() && Math.abs(yawDiff) < 2) {
			//if there's a minor difference in the rotation just set the rotation to it instead of continues steps to one side and back
			vehicle.rotationYaw += yawDiff;
			vehicle.moveHelper.stopMotion();
		} else if (vehicle.vehicleType.getBaseTurretRotationAmount() < 180 || Math.abs(yawDiff) > 120) {
			//if turret cannot rotate fully around, or if it can but yaw diff is great, turn towards target
			if (!Trig.isAngleBetween(vehicle.rotationYaw + yawDiff, vehicle.localTurretRotationHome - getMaxRotDifference(vehicle),
					vehicle.localTurretRotationHome + getMaxRotDifference(vehicle))) {
				if (yawDiff < 0) {
					vehicle.moveHelper.setStrafeInput((byte) 1); //left
				} else {
					vehicle.moveHelper.setStrafeInput((byte) -1); //right
				}
				vehicle.moveHelper.setForwardInput((byte) 0);
				vehicle.firingHelper.handleSoldierTargetInput(target.getX(), target.getY(), target.getZ());
				return true;
			}
		}
		return false;
	}

	private float getMaxRotDifference(VehicleBase vehicle) {
		return Math.min(vehicle.currentTurretRotationMax + 1.5f, 180f);
	}

	@Override
	public void resetTask() {
		npc.getVehicle().ifPresent(v -> v.moveHelper.setStrafeInput((byte) 0));
	}
}
