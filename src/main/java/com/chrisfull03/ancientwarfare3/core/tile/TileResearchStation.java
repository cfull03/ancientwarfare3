package com.chrisfull03.ancientwarfare3.core.tile;

import com.chrisfull03.ancientwarfare3.core.config.AWCoreConfig;
import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchStation;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreBlockEntities;
import com.chrisfull03.ancientwarfare3.core.interfaces.IWorkSite;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchBook;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import com.chrisfull03.ancientwarfare3.core.research.ResearchGoal;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class TileResearchStation extends TileOwned implements MenuProvider, IWorkSite {
	public final ItemStackHandler bookInventory = new ItemStackHandler(1) {
		@Override
		protected void onContentsChanged(int slot) {
			setChanged();
		}

		@Override
		public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
			return ItemResearchBook.getResearcherName(stack) != null ? super.insertItem(slot, stack, simulate) : stack;
		}
	};

	public final ItemStackHandler resourceInventory = new ItemStackHandler(9) {
		@Override
		protected void onContentsChanged(int slot) {
			setChanged();
		}
	};

	private int startCheckDelay = 0;
	private final int startCheckDelayMax = 40;

	public boolean useAdjacentInventory;
	public Direction inventoryDirection = Direction.NORTH;
	public Direction inventorySide = Direction.NORTH;

	private double maxEnergyStored = 1600;
	private double maxInput = 100;
	private double storedEnergy;

	public TileResearchStation(BlockPos pos, BlockState state) {
		super(AWCoreBlockEntities.RESEARCH_STATION.get(), pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, TileResearchStation tile) {
		tile.tickServer();
	}

	private void tickServer() {
		if (level == null || level.isClientSide) {
			return;
		}
		String name = getCrafterName();
		if (name == null) {
			return;
		}
		Optional<String> goal = ResearchTracker.INSTANCE.getCurrentGoal(level, name);
		boolean started = goal.isPresent();
		if (started && storedEnergy >= AWCoreConfig.ENERGY_PER_RESEARCH_UNIT.get()) {
			workTick(name, goal.get(), 1);
		} else if (!started) {
			startCheckDelay--;
			if (startCheckDelay <= 0) {
				tryStartNextResearch(name);
			}
		}
	}

	public boolean hasBook() {
		return !bookInventory.getStackInSlot(0).isEmpty();
	}

	@Nullable
	public String getCrafterName() {
		return ItemResearchBook.getResearcherName(bookInventory.getStackInSlot(0));
	}

	public double addTorque(@Nullable Direction from, double energy) {
		if (energy + storedEnergy > maxEnergyStored) {
			energy = maxEnergyStored - storedEnergy;
		}
		if (energy > maxInput) {
			energy = maxInput;
		}
		if (energy > 0) {
			storedEnergy += energy;
			setChanged();
		}
		return energy;
	}

	public double getMaxEnergyStored() {
		return maxEnergyStored;
	}

	public double getStoredEnergy() {
		return storedEnergy;
	}

	@Override
	public boolean hasWork() {
		return storedEnergy < maxEnergyStored;
	}

	@Override
	public void addEnergyFromPlayer(Player player) {
		storedEnergy += AWCoreConfig.ENERGY_PER_WORK_UNIT.get();
		if (storedEnergy > maxEnergyStored) {
			storedEnergy = maxEnergyStored;
		}
		setChanged();
	}

	@Override
	public WorkType getWorkType() {
		return WorkType.RESEARCH;
	}

	private void workTick(String name, String goal, int tickCount) {
		ResearchGoal g1 = ResearchRegistry.getResearch(goal);
		if (g1 == null) {
			return;
		}
		int progress = ResearchTracker.INSTANCE.getProgress(level, name);
		progress += tickCount;
		if (progress >= g1.getTotalResearchTime()) {
			ResearchTracker.INSTANCE.finishResearch(level, getCrafterName(), goal);
			tryStartNextResearch(name);
		} else {
			ResearchTracker.INSTANCE.setProgress(level, name, progress);
		}
		storedEnergy -= AWCoreConfig.ENERGY_PER_RESEARCH_UNIT.get();
		setChanged();
	}

	private void tryStartNextResearch(String name) {
		List<String> queue = ResearchTracker.INSTANCE.getResearchQueueFor(level, name);
		if (!queue.isEmpty()) {
			String goalName = queue.get(0);
			ResearchGoal goalInstance = ResearchRegistry.getResearch(goalName);
			if (goalInstance == null) {
				return;
			}
			if (goalInstance.tryStart(resourceInventory)) {
				ResearchTracker.INSTANCE.startResearch(level, name, goalName);
			} else if (useAdjacentInventory && level instanceof ServerLevel) {
				BlockPos adj = worldPosition.relative(inventoryDirection);
				IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, adj, inventorySide);
				if (handler != null && goalInstance.tryStart(handler)) {
					ResearchTracker.INSTANCE.startResearch(level, name, goalName);
				}
			}
		}
		startCheckDelay = startCheckDelayMax;
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.put("bookInventory", bookInventory.serializeNBT(registries));
		tag.put("resourceInventory", resourceInventory.serializeNBT(registries));
		tag.putBoolean("useAdjacentInventory", useAdjacentInventory);
		tag.putDouble("storedEnergy", storedEnergy);
		tag.putInt("inventoryDirection", inventoryDirection.ordinal());
		tag.putInt("inventorySide", inventorySide.ordinal());
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		if (tag.contains("bookInventory")) {
			bookInventory.deserializeNBT(registries, tag.getCompound("bookInventory"));
		}
		if (tag.contains("resourceInventory")) {
			resourceInventory.deserializeNBT(registries, tag.getCompound("resourceInventory"));
		}
		useAdjacentInventory = tag.getBoolean("useAdjacentInventory");
		storedEnergy = tag.getDouble("storedEnergy");
		inventoryDirection = Direction.values()[tag.getInt("inventoryDirection")];
		inventorySide = Direction.values()[tag.getInt("inventorySide")];
	}

	public void dropContents() {
		if (level == null || level.isClientSide) {
			return;
		}
		dropHandler(bookInventory);
		dropHandler(resourceInventory);
	}

	private void dropHandler(ItemStackHandler handler) {
		for (int i = 0; i < handler.getSlots(); i++) {
			ItemStack stack = handler.getStackInSlot(i);
			if (!stack.isEmpty()) {
				net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
			}
		}
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("block.ancientwarfare.research_station");
	}

	@Nullable
	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
		return new ContainerResearchStation(containerId, playerInventory, this);
	}
}
