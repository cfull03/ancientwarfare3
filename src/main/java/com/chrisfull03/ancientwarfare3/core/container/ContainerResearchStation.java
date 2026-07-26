package com.chrisfull03.ancientwarfare3.core.container;

import com.chrisfull03.ancientwarfare3.core.config.AWCoreConfig;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreMenus;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchBook;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import com.chrisfull03.ancientwarfare3.core.tile.TileResearchStation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.ArrayList;
import java.util.List;

public class ContainerResearchStation extends ContainerTileBase<TileResearchStation> {
	public boolean useAdjacentInventory;
	public String researcherName;
	public String currentGoal = "";
	public int progress = 0;
	public List<String> queuedResearch = new ArrayList<>();
	private boolean initSent;

	public ContainerResearchStation(int containerId, Inventory playerInventory, TileResearchStation tile) {
		super(AWCoreMenus.RESEARCH_STATION.get(), containerId, playerInventory, tile);
		initFromTile();
	}

	public ContainerResearchStation(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
		this(containerId, playerInventory, getTile(playerInventory, buffer.readBlockPos()));
	}

	private static TileResearchStation getTile(Inventory inv, BlockPos pos) {
		if (inv.player.level().getBlockEntity(pos) instanceof TileResearchStation tile) {
			return tile;
		}
		throw new IllegalStateException("Missing research station at " + pos);
	}

	private void initFromTile() {
		researcherName = tileEntity.getCrafterName();
		useAdjacentInventory = tileEntity.useAdjacentInventory;
		if (!player.level().isClientSide && researcherName != null) {
			currentGoal = ResearchTracker.INSTANCE.getCurrentGoal(player.level(), researcherName).orElse("");
			progress = ResearchTracker.INSTANCE.getProgress(player.level(), researcherName);
			queuedResearch.addAll(ResearchTracker.INSTANCE.getResearchQueueFor(player.level(), researcherName));
		}

		addSlot(new SlotItemHandler(tileEntity.bookInventory, 0, 8, 18 + 4) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return ItemResearchBook.getResearcherName(stack) != null;
			}
		});

		int yBase = 8 + 3 * 18 + 10 + 12 + 4 + 10;
		int slotNum = 0;
		for (int y1 = 0; y1 < 3; y1++) {
			int y2 = y1 * 18 + yBase;
			for (int x1 = 0; x1 < 3; x1++) {
				int x2 = x1 * 18 + 8 + 18;
				addSlot(new SlotItemHandler(tileEntity.resourceInventory, slotNum, x2, y2));
				slotNum++;
			}
		}
		addPlayerSlots();
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotClickedIndex) {
		ItemStack slotStackCopy = ItemStack.EMPTY;
		Slot theSlot = this.slots.get(slotClickedIndex);
		if (theSlot != null && theSlot.hasItem()) {
			ItemStack slotStack = theSlot.getItem();
			slotStackCopy = slotStack.copy();

			int playerSlotStart = tileEntity.bookInventory.getSlots() + tileEntity.resourceInventory.getSlots();
			int playerSlotEnd = playerSlotStart + playerSlots;
			if (slotClickedIndex < playerSlotStart) {
				if (!this.moveItemStackTo(slotStack, playerSlotStart, playerSlotEnd, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slotClickedIndex < playerSlotEnd) {
				if (!this.moveItemStackTo(slotStack, 1, playerSlotStart, false)) {
					return ItemStack.EMPTY;
				}
			}
			if (slotStack.isEmpty()) {
				theSlot.set(ItemStack.EMPTY);
			} else {
				theSlot.setChanged();
			}
			if (slotStack.getCount() == slotStackCopy.getCount()) {
				return ItemStack.EMPTY;
			}
			theSlot.onTake(player, slotStack);
		}
		return slotStackCopy;
	}

	@Override
	public void sendInitData() {
		CompoundTag tag = new CompoundTag();
		if (researcherName != null) {
			tag.putString("researcherName", researcherName);
		} else {
			tag.putBoolean("clearResearcher", true);
		}
		tag.putString("currentGoal", currentGoal);
		tag.putInt("progress", progress);
		if (!queuedResearch.isEmpty()) {
			ListTag list = new ListTag();
			queuedResearch.forEach(r -> list.add(StringTag.valueOf(r)));
			tag.put("queuedResearch", list);
		}
		tag.putBoolean("useAdjacentInventory", useAdjacentInventory);
		tag.putInt("inventoryDirection", tileEntity.inventoryDirection.ordinal());
		tag.putInt("inventorySide", tileEntity.inventorySide.ordinal());
		sendDataToClient(tag);
	}

	@Override
	public void handlePacketData(CompoundTag tag) {
		if (tag.contains("researcherName")) {
			researcherName = tag.getString("researcherName");
		} else if (tag.contains("clearResearcher")) {
			researcherName = null;
		}
		if (tag.contains("currentGoal")) {
			currentGoal = tag.getString("currentGoal");
		}
		if (tag.contains("progress")) {
			progress = tag.getInt("progress");
		}
		if (tag.contains("queuedResearch")) {
			queuedResearch.clear();
			ListTag list = tag.getList("queuedResearch", Tag.TAG_STRING);
			for (int i = 0; i < list.size(); i++) {
				queuedResearch.add(list.getString(i));
			}
		}
		if (this.researcherName == null) {
			this.queuedResearch.clear();
			this.progress = 0;
			this.currentGoal = "";
		}
		if (tag.contains("useAdjacentInventory")) {
			this.useAdjacentInventory = tag.getBoolean("useAdjacentInventory");
			if (!player.level().isClientSide) {
				tileEntity.useAdjacentInventory = useAdjacentInventory;
			}
		}
		if (tag.contains("inventoryDirection")) {
			tileEntity.inventoryDirection = Direction.values()[tag.getInt("inventoryDirection")];
		}
		if (tag.contains("inventorySide")) {
			tileEntity.inventorySide = Direction.values()[tag.getInt("inventorySide")];
		}
		if (tag.contains("queueAdd") && !player.level().isClientSide && researcherName != null) {
			ResearchTracker.INSTANCE.addQueuedGoal(player.level(), researcherName, tag.getString("queueAdd"));
		}
		if (tag.contains("queueRemove") && !player.level().isClientSide && researcherName != null) {
			ResearchTracker.INSTANCE.removeQueuedGoal(player.level(), researcherName, tag.getString("queueRemove"));
		}
		if (!player.level().isClientSide) {
			tileEntity.setChanged();
		}
		refreshGui();
	}

	@Override
	public void broadcastChanges() {
		super.broadcastChanges();
		if (player.level().isClientSide) {
			return;
		}
		if (!initSent) {
			sendInitData();
			initSent = true;
		}
		// AW2: do research while GUI is open
		tileEntity.addTorque(null, AWCoreConfig.RESEARCH_PER_TICK.get());

		CompoundTag tag = null;
		String name = tileEntity.getCrafterName();
		if (name == null && researcherName != null) {
			tag = new CompoundTag();
			researcherName = null;
			tag.putBoolean("clearResearcher", true);
			tag.putString("currentGoal", "");
			tag.putInt("progress", 0);
		} else if (name != null && (researcherName == null || !name.equals(researcherName))) {
			tag = new CompoundTag();
			researcherName = name;
			tag.putString("researcherName", name);
			currentGoal = ResearchTracker.INSTANCE.getCurrentGoal(player.level(), researcherName).orElse("");
			tag.putString("currentGoal", currentGoal);
			progress = ResearchTracker.INSTANCE.getProgress(player.level(), researcherName);
			tag.putInt("progress", progress);
		} else if (name != null) {
			String g = ResearchTracker.INSTANCE.getCurrentGoal(player.level(), researcherName).orElse("");
			if (!g.equals(currentGoal)) {
				tag = new CompoundTag();
				currentGoal = g;
				tag.putString("currentGoal", currentGoal);
			}
			int p = ResearchTracker.INSTANCE.getProgress(player.level(), researcherName);
			if (p != progress) {
				if (tag == null) {
					tag = new CompoundTag();
				}
				progress = p;
				tag.putInt("progress", progress);
			}
		}

		if (researcherName != null) {
			List<String> queue = ResearchTracker.INSTANCE.getResearchQueueFor(player.level(), researcherName);
			if (!queue.equals(queuedResearch)) {
				if (tag == null) {
					tag = new CompoundTag();
				}
				queuedResearch.clear();
				queuedResearch.addAll(queue);
				ListTag list = new ListTag();
				queuedResearch.forEach(r -> list.add(StringTag.valueOf(r)));
				tag.put("queuedResearch", list);
			}
		} else {
			queuedResearch.clear();
		}

		if (tileEntity.useAdjacentInventory != useAdjacentInventory) {
			if (tag == null) {
				tag = new CompoundTag();
			}
			this.useAdjacentInventory = tileEntity.useAdjacentInventory;
			tag.putBoolean("useAdjacentInventory", useAdjacentInventory);
		}

		if (tag != null) {
			sendDataToClient(tag);
		}
	}

	public void toggleUseAdjacentInventory() {
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("useAdjacentInventory", !useAdjacentInventory);
		useAdjacentInventory = !useAdjacentInventory;
		sendDataToServer(tag);
	}

	public void onSidePressed() {
		int o = (tileEntity.inventorySide.ordinal() + 1) % Direction.values().length;
		CompoundTag tag = new CompoundTag();
		tag.putInt("inventorySide", o);
		sendDataToServer(tag);
		tileEntity.inventorySide = Direction.values()[o];
	}

	public void onDirPressed() {
		int o = (tileEntity.inventoryDirection.ordinal() + 1) % Direction.values().length;
		CompoundTag tag = new CompoundTag();
		tag.putInt("inventoryDirection", o);
		sendDataToServer(tag);
		tileEntity.inventoryDirection = Direction.values()[o];
	}

	public void queueResearch(String goal) {
		CompoundTag tag = new CompoundTag();
		tag.putString("queueAdd", goal);
		sendDataToServer(tag);
	}

	public void dequeueResearch(String goal) {
		CompoundTag tag = new CompoundTag();
		tag.putString("queueRemove", goal);
		sendDataToServer(tag);
	}
}
