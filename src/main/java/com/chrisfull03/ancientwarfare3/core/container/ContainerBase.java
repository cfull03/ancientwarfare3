package com.chrisfull03.ancientwarfare3.core.container;

import com.chrisfull03.ancientwarfare3.core.interfaces.IContainerGuiCallback;
import com.chrisfull03.ancientwarfare3.core.network.PacketGui;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public abstract class ContainerBase extends AbstractContainerMenu {
	public final Player player;
	private IContainerGuiCallback gui;
	public int playerSlots = 0;

	protected ContainerBase(@Nullable MenuType<?> type, int containerId, Inventory playerInventory) {
		super(type, containerId);
		this.player = playerInventory.player;
	}

	public final void setGui(IContainerGuiCallback gui) {
		this.gui = gui;
	}

	protected int addPlayerSlots(int tx, int ty, int gap) {
		Inventory inv = player.getInventory();
		for (int x = 0; x < 9; ++x) {
			addSlot(new Slot(inv, x, tx + x * 18, ty + gap + 3 * 18));
		}
		for (int y = 0; y < 3; ++y) {
			for (int x = 0; x < 9; ++x) {
				addSlot(new Slot(inv, y * 9 + x + 9, tx + x * 18, ty + y * 18));
			}
		}
		playerSlots = 36;
		return ty + (4 * 18) + gap;
	}

	protected int addPlayerSlots(int ty) {
		return addPlayerSlots(8, ty, 4);
	}

	protected int addPlayerSlots() {
		return addPlayerSlots(8, 240 - 4 - 8 - 4 * 18, 4);
	}

	protected final void sendDataToGui(CompoundTag data) {
		if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
			CompoundTag wrapper = new CompoundTag();
			wrapper.put("gui", data);
			PacketGui.sendToPlayer(serverPlayer, wrapper);
		}
	}

	protected void sendDataToServer(String tagName, Tag tag) {
		CompoundTag compoundTag = new CompoundTag();
		compoundTag.put(tagName, tag);
		sendDataToServer(compoundTag);
	}

	protected void sendDataToServer(CompoundTag data) {
		if (player.level().isClientSide) {
			PacketGui.sendToServer(data);
		}
	}

	protected void sendDataToClient(CompoundTag data) {
		if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
			PacketGui.sendToPlayer(serverPlayer, data);
		}
	}

	public final void onPacketData(CompoundTag data) {
		if (data.contains("gui")) {
			if (gui != null) {
				gui.handlePacketData(data.getCompound("gui"));
			}
		} else {
			handlePacketData(data);
		}
	}

	public void sendInitData() {}

	public void handlePacketData(CompoundTag tag) {}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	public void refreshGui() {
		if (gui != null) {
			gui.refreshGui();
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}
}
