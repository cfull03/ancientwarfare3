package com.chrisfull03.ancientwarfare3.automation.tile.torque;

import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationConfig;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITorque.ITorqueTile;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITorque.TorqueCell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public abstract class TileTorqueShaft extends TileTorqueSingleCell {
	private TileTorqueShaft prev;
	private TileTorqueShaft next;
	private boolean prevNeighborInvalid = true;
	private boolean nextNeighborInvalid = true;

	protected TileTorqueShaft(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		double max = getMaxTransfer();
		torqueCell = new TorqueCell(max, max, max, getEfficiency());
	}

	protected abstract double getEfficiency();

	protected abstract double getMaxTransfer();

	@Override
	protected void serverNetworkSynch() {
		if (prev() == null) {
			TileTorqueShaft last = this;
			TileTorqueShaft n = next();
			double totalPower = torqueCell.getEnergy();
			double num = 1;
			while (n != null) {
				totalPower += n.torqueCell.getEnergy();
				last = n;
				num++;
				n = n.next;
			}
			double avg = totalPower / num;
			double perc = avg / torqueCell.getMaxEnergy();
			double lastOut = last.torqueOut;

			int percent = (int) (perc * 100.d);
			int percent2 = last.torqueCell.getMaxOutput() > 0
					? (int) ((lastOut / last.torqueCell.getMaxOutput()) * 100.d)
					: 0;
			percent = Math.max(percent, percent2);
			if (percent != clientDestEnergyState) {
				clientDestEnergyState = percent;
				sendSideRotation(getPrimaryFacing(), percent);
			}
		}
	}

	@Override
	protected void updateRotation() {
		if (prev() == null) {
			if (clientEnergyState > 0) {
				lastRotationDiff = -(AWAutomationConfig.LOW_RPT * clientEnergyState * 0.01d)
						* AWAutomationConfig.TO_RADIANS;
				rotation += lastRotationDiff;
				rotation %= Math.PI * 2;
			}
			TileTorqueShaft n = next;
			while (n != null) {
				n.rotation = rotation;
				n.lastRotationDiff = lastRotationDiff;
				n = n.next;
			}
		}
	}

	@Override
	protected void onNeighborCacheInvalidated() {
		invalidateNeighborCache();
		invalidateLocalCache();
	}

	private void invalidateLocalCache() {
		prevNeighborInvalid = true;
		nextNeighborInvalid = true;
		prev = next = null;
	}

	private void invalidateNeighborCache() {
		if (next != null) {
			next.invalidateLocalCache();
		}
		if (prev != null) {
			prev.invalidateLocalCache();
		}
	}

	@Nullable
	public TileTorqueShaft prev() {
		if (prevNeighborInvalid) {
			prevNeighborInvalid = false;
			ITorqueTile input = getTorqueCache()[orientation.getOpposite().ordinal()];
			if (input instanceof TileTorqueShaft shaft
					&& input.getClass() == this.getClass()
					&& input.canOutputTorque(orientation)) {
				if (prev == null && level != null) {
					level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
				}
				prev = shaft;
				prev.next = this;
			}
		}
		return prev;
	}

	@Nullable
	public TileTorqueShaft next() {
		if (nextNeighborInvalid) {
			nextNeighborInvalid = false;
			ITorqueTile output = getTorqueCache()[orientation.ordinal()];
			if (output instanceof TileTorqueShaft shaft
					&& output.getClass() == this.getClass()
					&& output.canInputTorque(orientation.getOpposite())) {
				next = shaft;
				next.prev = this;
			}
		}
		return next;
	}

	@Override
	public float getClientOutputRotation(Direction from, float delta) {
		return getRenderRotation(rotation, lastRotationDiff, delta);
	}
}
