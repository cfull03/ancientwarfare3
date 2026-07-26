package com.chrisfull03.ancientwarfare3.core.interfaces;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

/**
 * Torque energy API ported from AW2. Tiles output their own power; neighbors do not pull.
 */
public final class ITorque {
	private ITorque() {}

	public interface ITorqueTile {
		double getMaxTorque(@Nullable Direction from);

		double getTorqueStored(@Nullable Direction from);

		double addTorque(@Nullable Direction from, double energy);

		double drainTorque(Direction from, double energy);

		double getMaxTorqueOutput(Direction from);

		double getMaxTorqueInput(@Nullable Direction from);

		boolean canOutputTorque(Direction from);

		boolean canInputTorque(Direction from);

		boolean useOutputRotation(@Nullable Direction from);

		float getClientOutputRotation(Direction from, float delta);
	}

	public static class TorqueCell {
		private final double maxInput;
		private final double maxOutput;
		private final double maxEnergy;
		private final double efficiency;
		protected double energy;

		public TorqueCell(double in, double out, double max, double eff) {
			maxInput = in;
			maxOutput = out;
			maxEnergy = max;
			efficiency = eff;
		}

		public double getEfficiency() {
			return efficiency;
		}

		public double getEnergy() {
			return energy;
		}

		public double getMaxEnergy() {
			return maxEnergy;
		}

		public void setEnergy(double in) {
			energy = Math.max(0, Math.min(in, maxEnergy));
		}

		public double addEnergy(double in) {
			if (Double.isNaN(in)) {
				throw new IllegalArgumentException("Requested input may not be NaN");
			}
			in = Math.min(getMaxTickInput(), in);
			energy += in;
			return in;
		}

		public double drainEnergy(double request) {
			if (Double.isNaN(request)) {
				throw new IllegalArgumentException("Requested drain may not be NaN");
			}
			request = Math.min(getMaxTickOutput(), request);
			energy -= request;
			return request;
		}

		public double getMaxInput() {
			return maxInput;
		}

		public double getMaxOutput() {
			return maxOutput;
		}

		public double getMaxTickInput() {
			return Math.min(maxInput, getMaxEnergy() - getEnergy());
		}

		public double getMaxTickOutput() {
			return Math.min(maxOutput, getEnergy());
		}

		public CompoundTag writeToNBT(CompoundTag tag) {
			tag.putDouble("energy", energy);
			return tag;
		}

		public void readFromNBT(CompoundTag tag) {
			energy = tag.getDouble("energy");
		}

		public double getPercentFull() {
			return maxEnergy > 0.d ? energy / maxEnergy : 0.d;
		}
	}

	public static class SidedTorqueCell extends TorqueCell {
		private final Direction dir;
		private final ITorqueTile owner;

		public SidedTorqueCell(double in, double out, double max, double eff, Direction dir, ITorqueTile owner) {
			super(in, out, max, eff);
			this.dir = dir;
			this.owner = owner;
		}

		@Override
		public double getMaxTickInput() {
			return owner.canInputTorque(dir) ? super.getMaxTickInput() : 0;
		}

		@Override
		public double getMaxTickOutput() {
			return owner.canOutputTorque(dir) ? super.getMaxTickOutput() : 0;
		}

		@Override
		public double addEnergy(double in) {
			return owner.canInputTorque(dir) ? super.addEnergy(in) : 0;
		}

		@Override
		public double drainEnergy(double request) {
			return owner.canOutputTorque(dir) ? super.drainEnergy(request) : 0;
		}
	}
}
