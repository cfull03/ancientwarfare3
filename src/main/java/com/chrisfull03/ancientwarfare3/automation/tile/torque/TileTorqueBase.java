package com.chrisfull03.ancientwarfare3.automation.tile.torque;

import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationConfig;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.IRotatableTile;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITorque.ITorqueTile;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITorque.TorqueCell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Torque tile base — neighbor cache, transfer helper, facing. RF bridging deferred.
 */
public abstract class TileTorqueBase extends BlockEntity implements ITorqueTile, IRotatableTile {
	public static final int DIRECTION_LENGTH = Direction.values().length;
	private static final String ORIENTATION_TAG = "orientation";

	protected Direction orientation = Direction.NORTH;
	protected int networkUpdateTicks;

	private ITorqueTile[] torqueCache;

	protected double torqueIn;
	protected double torqueOut;
	protected double torqueLoss;
	protected double prevEnergy;

	protected TileTorqueBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public final ITorqueTile[] getTorqueCache() {
		if (torqueCache == null) {
			buildTorqueCache();
		}
		return torqueCache;
	}

	private void buildTorqueCache() {
		if (level == null) {
			throw new IllegalStateException("Attempt to build neighbor cache on null level");
		}
		ITorqueTile[] cache = new ITorqueTile[DIRECTION_LENGTH];
		for (Direction dir : Direction.values()) {
			if (!canOutputTorque(dir) && !canInputTorque(dir)) {
				continue;
			}
			BlockPos offsetPos = worldPosition.relative(dir);
			if (!level.isLoaded(offsetPos)) {
				continue;
			}
			if (level.getBlockEntity(offsetPos) instanceof ITorqueTile torqueTile) {
				cache[dir.ordinal()] = torqueTile;
			}
		}
		this.torqueCache = cache;
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		invalidateTorqueCache();
	}

	@Override
	public void onLoad() {
		super.onLoad();
		invalidateTorqueCache();
	}

	public void onNeighborTileChanged() {
		invalidateTorqueCache();
	}

	private void invalidateTorqueCache() {
		torqueCache = null;
		onNeighborCacheInvalidated();
	}

	protected void onNeighborCacheInvalidated() {}

	@Override
	public final void setPrimaryFacing(Direction d) {
		this.orientation = d;
		if (level != null) {
			level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
			invalidateTorqueCache();
			setChanged();
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
	}

	@Override
	public final Direction getPrimaryFacing() {
		return orientation;
	}

	public boolean onBlockClicked(Player player) {
		if (level != null && !level.isClientSide) {
			player.displayClientMessage(Component.translatable(
					"guistrings.automation.torque.values",
					String.format("%.2f", getTotalTorque()),
					String.format("%.2f", getTorqueIn()),
					String.format("%.2f", getTorqueOut()),
					String.format("%.2f", getTorqueLoss())), true);
		}
		return true;
	}

	protected void updateRotation() {
		throw new UnsupportedOperationException();
	}

	protected void clientNetworkUpdate() {
		throw new UnsupportedOperationException();
	}

	protected void serverNetworkSynch() {
		throw new UnsupportedOperationException();
	}

	protected abstract void handleClientRotationData(Direction side, int value);

	protected abstract double getTotalTorque();

	private double getTorqueOut() {
		return torqueOut;
	}

	private double getTorqueIn() {
		return torqueIn;
	}

	private double getTorqueLoss() {
		return torqueLoss;
	}

	protected final void serverNetworkUpdate() {
		if (!AWAutomationConfig.ENABLE_SERVER_ENERGY_NETWORK.get()) {
			return;
		}
		networkUpdateTicks--;
		if (networkUpdateTicks <= 0) {
			networkUpdateTicks = AWAutomationConfig.ENERGY_NETWORK_UPDATE_FREQUENCY.get();
			serverNetworkSynch();
		}
	}

	protected void sendSideRotation(Direction side, int value) {
		if (level != null && !level.isClientSide) {
			level.blockEvent(worldPosition, getBlockState().getBlock(), side.ordinal(), value & 0xff);
		}
	}

	protected final double transferPowerTo(Direction from) {
		ITorqueTile[] tc = getTorqueCache();
		ITorqueTile neighbor = tc[from.ordinal()];
		if (neighbor != null && neighbor.canInputTorque(from.getOpposite())) {
			return drainTorque(from, neighbor.addTorque(from.getOpposite(), getMaxTorqueOutput(from)));
		}
		return 0;
	}

	protected final double applyPowerDrain(TorqueCell cell) {
		double e = cell.getEnergy();
		cell.setEnergy(e * cell.getEfficiency());
		return cell.getEnergy() - e;
	}

	protected final float getRenderRotation(double rotation, double lastRotationDiff, float partialTicks) {
		return (float) (rotation - (lastRotationDiff * (1 - partialTicks)));
	}

	public boolean handleClientEvent(int a, int b) {
		if (level != null && level.isClientSide && a >= 0 && a < DIRECTION_LENGTH) {
			networkUpdateTicks = AWAutomationConfig.ENERGY_NETWORK_UPDATE_FREQUENCY.get();
			handleClientRotationData(Direction.values()[a], b);
			return true;
		}
		return true;
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt(ORIENTATION_TAG, orientation.ordinal());
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		orientation = Direction.values()[tag.getInt(ORIENTATION_TAG)];
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = super.getUpdateTag(registries);
		tag.putInt(ORIENTATION_TAG, orientation.ordinal());
		return tag;
	}

	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
		super.handleUpdateTag(tag, registries);
		orientation = Direction.values()[tag.getInt(ORIENTATION_TAG)];
		invalidateTorqueCache();
	}

	@Nullable
	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	public static void clientTick(Level level, BlockPos pos, BlockState state, TileTorqueBase tile) {
		tile.tickClient();
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, TileTorqueBase tile) {
		tile.tickServer();
	}

	protected abstract void tickServer();

	protected abstract void tickClient();
}
