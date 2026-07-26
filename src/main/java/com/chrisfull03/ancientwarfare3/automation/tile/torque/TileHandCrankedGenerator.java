package com.chrisfull03.ancientwarfare3.automation.tile.torque;

import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationConfig;
import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationBlockEntities;
import com.chrisfull03.ancientwarfare3.core.config.AWCoreConfig;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITorque.TorqueCell;
import com.chrisfull03.ancientwarfare3.core.interfaces.IWorkSite;
import com.chrisfull03.ancientwarfare3.core.owner.IOwnable;
import com.chrisfull03.ancientwarfare3.core.owner.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TileHandCrankedGenerator extends TileTorqueSingleCell implements IWorkSite, IOwnable {
	private Owner owner = Owner.EMPTY;
	private final TorqueCell inputCell;

	private double clientInputEnergy;
	private int clientInputDestEnergy;
	private double inputRotation;
	private double lastInputRotationDiff;

	public TileHandCrankedGenerator(BlockPos pos, BlockState state) {
		super(AWAutomationBlockEntities.HAND_CRANKED_GENERATOR_TILE.get(), pos, state);
		double eff = AWAutomationConfig.LOW_EFFICIENCY_FACTOR.get();
		torqueCell = new TorqueCell(0, 32, 32, eff);
		inputCell = new TorqueCell(32, 0, 150, eff);
	}

	@Override
	protected void tickServer() {
		serverNetworkUpdate();
		torqueIn = torqueCell.getEnergy() - prevEnergy;
		balancePower();
		torqueOut = transferPowerTo(getPrimaryFacing());
		torqueLoss = applyPowerDrain(torqueCell);
		torqueLoss += applyPowerDrain(inputCell);
		prevEnergy = torqueCell.getEnergy();
		setChanged();
	}

	private void balancePower() {
		double trans = Math.min(2.d, torqueCell.getMaxEnergy() - torqueCell.getEnergy());
		trans = Math.min(trans, inputCell.getEnergy());
		inputCell.setEnergy(inputCell.getEnergy() - trans);
		torqueCell.setEnergy(torqueCell.getEnergy() + trans);
	}

	@Override
	protected void serverNetworkSynch() {
		super.serverNetworkSynch();
		int percent = (int) (inputCell.getPercentFull() * 100d);
		if (percent != clientInputDestEnergy) {
			clientInputDestEnergy = percent;
			sendSideRotation(Direction.UP, percent);
		}
	}

	@Override
	protected void updateRotation() {
		super.updateRotation();
		if (clientInputEnergy > 0) {
			lastInputRotationDiff = -(AWAutomationConfig.LOW_RPT * clientInputEnergy * 0.01d)
					* AWAutomationConfig.TO_RADIANS;
			inputRotation += lastInputRotationDiff;
			inputRotation %= Math.PI * 2;
		}
	}

	@Override
	protected void clientNetworkUpdate() {
		if (!Mth.equal((float) clientEnergyState, clientDestEnergyState)
				|| !Mth.equal((float) clientInputEnergy, clientInputDestEnergy)) {
			if (networkUpdateTicks >= 0) {
				clientEnergyState += (clientDestEnergyState - clientEnergyState) / ((double) networkUpdateTicks + 1.d);
				clientInputEnergy += (clientInputDestEnergy - clientInputEnergy) / ((double) networkUpdateTicks + 1.d);
				networkUpdateTicks--;
			} else {
				clientEnergyState = clientDestEnergyState;
				clientInputEnergy = clientInputDestEnergy;
			}
		}
	}

	@Override
	protected void handleClientRotationData(Direction side, int value) {
		super.handleClientRotationData(side, value);
		if (side == Direction.UP) {
			clientInputDestEnergy = value;
		}
	}

	@Override
	public boolean hasWork() {
		return inputCell.getEnergy() < inputCell.getMaxEnergy();
	}

	@Override
	public void addEnergyFromPlayer(Player player) {
		inputCell.setEnergy(inputCell.getEnergy()
				+ AWCoreConfig.ENERGY_PER_WORK_UNIT.get()
				* AWAutomationConfig.HAND_CRANKED_GENERATOR_OUTPUT.get());
		setChanged();
	}

	@Override
	public WorkType getWorkType() {
		return WorkType.CRAFTING;
	}

	@Override
	public boolean isOwner(Player player) {
		return owner.isOwnerOrSameTeamOrFriend(player);
	}

	@Override
	public void setOwner(Player player) {
		owner = new Owner(player);
		setChanged();
	}

	@Override
	public void setOwner(Owner owner) {
		this.owner = owner == null ? Owner.EMPTY : owner;
		setChanged();
	}

	@Override
	public Owner getOwner() {
		return owner;
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		owner.serializeToNBT(tag);
		tag.putDouble("inputEnergy", inputCell.getEnergy());
		tag.putInt("clientInputEnergy", clientInputDestEnergy);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		owner = Owner.deserializeFromNBT(tag);
		inputCell.setEnergy(tag.getDouble("inputEnergy"));
		clientInputDestEnergy = tag.getInt("clientInputEnergy");
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = super.getUpdateTag(registries);
		tag.putInt("clientInputDestEnergy", clientInputDestEnergy);
		return tag;
	}

	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
		super.handleUpdateTag(tag, registries);
		clientInputDestEnergy = tag.getInt("clientInputDestEnergy");
	}

	@Override
	public double getMaxTorque(@Nullable Direction from) {
		return inputCell.getMaxEnergy() + torqueCell.getMaxEnergy();
	}

	@Override
	public double getTorqueStored(@Nullable Direction from) {
		return inputCell.getEnergy() + torqueCell.getEnergy();
	}

	@Override
	public double addTorque(@Nullable Direction from, double energy) {
		if (from == getPrimaryFacing()) {
			return 0;
		} else if (from == Direction.UP || from == null) {
			return inputCell.addEnergy(energy);
		}
		return 0;
	}

	@Override
	public double drainTorque(Direction from, double energy) {
		if (from == getPrimaryFacing()) {
			return torqueCell.drainEnergy(energy);
		}
		return 0;
	}

	@Override
	public double getMaxTorqueOutput(Direction from) {
		if (from == getPrimaryFacing()) {
			return torqueCell.getMaxTickOutput();
		}
		return 0;
	}

	@Override
	public double getMaxTorqueInput(@Nullable Direction from) {
		return 0;
	}

	@Override
	public boolean canInputTorque(Direction from) {
		return false;
	}

	@Override
	public float getClientOutputRotation(Direction from, float delta) {
		if (from == getPrimaryFacing()) {
			return getRenderRotation(rotation, lastRotationDiff, delta);
		} else if (from == Direction.UP) {
			return getRenderRotation(inputRotation, lastInputRotationDiff, delta);
		}
		return 0;
	}

	@Override
	public boolean useOutputRotation(@Nullable Direction from) {
		return true;
	}

	@Override
	protected double getTotalTorque() {
		return inputCell.getEnergy() + torqueCell.getEnergy();
	}
}
