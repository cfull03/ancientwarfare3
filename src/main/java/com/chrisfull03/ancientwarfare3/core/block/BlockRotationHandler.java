package com.chrisfull03.ancientwarfare3.core.block;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;

/**
 * Minimal AW2 rotation helper for torque / rotatable automation blocks.
 */
public final class BlockRotationHandler {
	private BlockRotationHandler() {}

	public static Direction getFaceForPlacement(LivingEntity entity, IRotatableBlock block, Direction sideHit) {
		if (block.getRotationType() == RotationType.NONE) {
			return Direction.NORTH;
		}
		Direction facing = entity.getDirection();
		if (block.getRotationType() == RotationType.SIX_WAY && sideHit.getAxis() == Direction.Axis.Y) {
			facing = sideHit.getOpposite();
		}
		if (block.invertFacing()) {
			facing = facing.getOpposite();
		}
		return facing;
	}

	public interface IRotatableBlock {
		RotationType getRotationType();

		boolean invertFacing();
	}

	public interface IRotatableTile {
		Direction getPrimaryFacing();

		void setPrimaryFacing(Direction face);
	}

	public enum RotationType {
		FOUR_WAY,
		SIX_WAY,
		NONE
	}
}
