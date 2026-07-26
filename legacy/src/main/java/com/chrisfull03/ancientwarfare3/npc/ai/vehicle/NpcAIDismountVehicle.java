package com.chrisfull03.ancientwarfare3.npc.ai.vehicle;

import com.chrisfull03.ancientwarfare3.npc.ai.NpcAI;
import com.chrisfull03.ancientwarfare3.npc.entity.NpcBase;
import com.chrisfull03.ancientwarfare3.npc.entity.vehicle.IVehicleUser;

public class NpcAIDismountVehicle<T extends NpcBase & IVehicleUser> extends NpcAI<T> {
	public NpcAIDismountVehicle(T npc) {
		super(npc);
	}

	@Override
	public boolean shouldExecute() {
		return super.shouldExecute() && npc.isRidingVehicle() && !npc.canContinueRidingVehicle();
	}

	@Override
	public void startExecuting() {
		npc.dismountRidingEntity();
		npc.getVehicle().ifPresent(v -> v.moveHelper.stopMotion()); //stop motion in case it started moving based on some other AI task (like AIM one)
		npc.resetVehicle();
	}
}
