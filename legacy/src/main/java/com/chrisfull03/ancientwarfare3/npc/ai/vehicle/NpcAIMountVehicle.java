package com.chrisfull03.ancientwarfare3.npc.ai.vehicle;

import net.minecraft.entity.Entity;
import com.chrisfull03.ancientwarfare3.npc.ai.NpcAI;
import com.chrisfull03.ancientwarfare3.npc.entity.NpcBase;
import com.chrisfull03.ancientwarfare3.npc.entity.vehicle.IVehicleUser;

public class NpcAIMountVehicle<T extends NpcBase & IVehicleUser> extends NpcAI<T> {
	private static final double MOUNT_REACH = 1.0D;

	public NpcAIMountVehicle(T npc) {
		super(npc);
	}

	@Override
	public boolean shouldExecute() {
		return super.shouldExecute() && !npc.isRiding() && npc.canContinueRidingVehicle() && !npc.getVehicle().map(Entity::isBeingRidden).orElse(false);
	}

	@Override
	public void updateTask() {
		npc.getVehicle().ifPresent(vehicle -> {
			double distance = npc.getDistanceSq(vehicle.getPosition());

			if (npc.getEntityBoundingBox().grow(MOUNT_REACH).intersects(vehicle.getEntityBoundingBox())) {
				npc.startRiding(vehicle);
			} else {
				moveToPosition(vehicle.getPosition(), distance);
				npc.addAITask(TASK_MOVE);
			}
		});
	}

	@Override
	public void resetTask() {
		super.resetTask();
		npc.resetVehicle();
		npc.removeAITask(TASK_MOVE);
	}
}
