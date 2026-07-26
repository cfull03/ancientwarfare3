package com.chrisfull03.ancientwarfare3.automation.tile.torque;

import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationConfig;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITorque.TorqueCell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Single-cell torque tile with rotation sync helpers.
 */
public abstract class TileTorqueSingleCell extends TileTorqueBase {
	private static final String CLIENT_ENERGY_TAG = "clientEnergy";
	private static final String TORQUE_ENERGY_TAG = "torqueEnergy";

	protected TorqueCell torqueCell;

	/** Client: 0–100 percent of max rotation. */
	protected double clientEnergyState;
	/** Server/client: integer percent destination. */
	protected int clientDestEnergyState;
	protected double rotation;
	protected double lastRotationDiff;

	protected TileTorqueSingleCell(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	protected void tickServer() {
		serverNetworkUpdate();
		torqueIn = torqueCell.getEnergy() - prevEnergy;
		torqueLoss = applyPowerDrain(torqueCell);
		torqueOut = transferPowerTo(getPrimaryFacing());
		prevEnergy = torqueCell.getEnergy();
		setChanged();
	}

	@Override
	protected void tickClient() {
		clientNetworkUpdate();
		updateRotation();
	}

	@Override
	protected void serverNetworkSynch() {
		int percent = (int) (torqueCell.getPercentFull() * 100.d);
		int percent2 = torqueCell.getMaxOutput() > 0
				? (int) ((torqueOut / torqueCell.getMaxOutput()) * 100.d)
				: 0;
		percent = Math.max(percent, percent2);
		if (percent != clientDestEnergyState) {
			clientDestEnergyState = percent;
			sendSideRotation(getPrimaryFacing(), percent);
		}
	}

	@Override
	protected void updateRotation() {
		if (clientEnergyState > 0) {
			lastRotationDiff = -(AWAutomationConfig.LOW_RPT * clientEnergyState * 0.01d)
					* AWAutomationConfig.TO_RADIANS;
			rotation += lastRotationDiff;
			rotation %= Math.PI * 2;
		}
	}

	@Override
	protected void clientNetworkUpdate() {
		if (!Mth.equal((float) clientEnergyState, clientDestEnergyState)) {
			if (networkUpdateTicks > 0) {
				clientEnergyState += (clientDestEnergyState - clientEnergyState) / (double) networkUpdateTicks;
				networkUpdateTicks--;
			} else {
				clientEnergyState = clientDestEnergyState;
			}
		}
	}

	@Override
	protected void handleClientRotationData(Direction side, int value) {
		if (side == orientation) {
			clientDestEnergyState = value;
			networkUpdateTicks = AWAutomationConfig.ENERGY_NETWORK_UPDATE_FREQUENCY.get();
		}
	}

	@Override
	public double getMaxTorque(@Nullable Direction from) {
		return torqueCell.getMaxEnergy();
	}

	@Override
	public double getTorqueStored(@Nullable Direction from) {
		return torqueCell.getEnergy();
	}

	@Override
	public double addTorque(@Nullable Direction from, double energy) {
		return torqueCell.addEnergy(energy);
	}

	@Override
	public double drainTorque(Direction from, double energy) {
		return torqueCell.drainEnergy(energy);
	}

	@Override
	public double getMaxTorqueOutput(Direction from) {
		return canOutputTorque(from) ? torqueCell.getMaxTickOutput() : 0;
	}

	@Override
	public double getMaxTorqueInput(@Nullable Direction from) {
		return canInputTorque(from) ? torqueCell.getMaxTickInput() : 0;
	}

	@Override
	public boolean useOutputRotation(@Nullable Direction from) {
		return true;
	}

	@Override
	protected double getTotalTorque() {
		return torqueCell.getEnergy();
	}

	@Override
	public boolean canOutputTorque(Direction towards) {
		return towards == orientation;
	}

	@Override
	public boolean canInputTorque(Direction from) {
		return from == orientation.getOpposite();
	}

	@Override
	public float getClientOutputRotation(Direction from, float delta) {
		return from == orientation ? getRenderRotation(rotation, lastRotationDiff, delta) : 0;
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putDouble(TORQUE_ENERGY_TAG, torqueCell.getEnergy());
		tag.putInt(CLIENT_ENERGY_TAG, clientDestEnergyState);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		torqueCell.setEnergy(tag.getDouble(TORQUE_ENERGY_TAG));
		clientDestEnergyState = tag.getInt(CLIENT_ENERGY_TAG);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = super.getUpdateTag(registries);
		tag.putInt(CLIENT_ENERGY_TAG, clientDestEnergyState);
		return tag;
	}

	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
		super.handleUpdateTag(tag, registries);
		clientDestEnergyState = tag.getInt(CLIENT_ENERGY_TAG);
	}
}
