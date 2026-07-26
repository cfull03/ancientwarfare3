package com.chrisfull03.ancientwarfare3.vehicle.init;

import net.minecraft.entity.Entity;
import com.chrisfull03.ancientwarfare3.core.entity.AWEntityRegistry;
import com.chrisfull03.ancientwarfare3.core.entity.AWEntityRegistry.EntityDeclaration;
import com.chrisfull03.ancientwarfare3.vehicle.AncientWarfareVehicles;
import com.chrisfull03.ancientwarfare3.vehicle.entity.VehicleBase;
import com.chrisfull03.ancientwarfare3.vehicle.missiles.MissileBase;

public class AWVehicleEntities {

	private static int nextID = 0;

	public static void load() {
		EntityDeclaration reg = new VehiculeDeclaration(VehicleBase.class, AWEntityRegistry.VEHICLE);
		AWEntityRegistry.registerEntity(reg);

		reg = new VehiculeDeclaration(MissileBase.class, AWEntityRegistry.MISSILE);
		AWEntityRegistry.registerEntity(reg);
	}

	private static class VehiculeDeclaration extends EntityDeclaration {

		public VehiculeDeclaration(Class<? extends Entity> entityClass, String entityName) {
			super(entityClass, entityName, nextID++, AncientWarfareVehicles.MOD_ID);
		}

		@Override
		public Object mod() {
			return AncientWarfareVehicles.instance;
		}

		@Override
		public int trackingRange() {
			return 120;
		}

		@Override
		public int updateFrequency() {
			return 3;
		}

		@Override
		public boolean sendsVelocityUpdates() {
			return true;
		}
	}
}
