package com.chrisfull03.ancientwarfare3.core.research;

import com.chrisfull03.ancientwarfare3.core.network.PacketResearchInit;
import com.chrisfull03.ancientwarfare3.core.network.PacketResearchStart;
import com.chrisfull03.ancientwarfare3.core.network.PacketResearchUpdate;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class ResearchTracker {
	public static final ResearchTracker INSTANCE = new ResearchTracker();

	private final ResearchData clientData = new ResearchData();

	private ResearchTracker() {}

	@SubscribeEvent
	public void playerLogInEvent(PlayerEvent.PlayerLoggedInEvent evt) {
		if (!(evt.getEntity() instanceof ServerPlayer player)) {
			return;
		}
		ServerLevel level = player.serverLevel();
		getResearchData(level).onPlayerLogin(player);
		PacketDistributor.sendToPlayer(player, new PacketResearchInit(getResearchData(level).serializeForPacket()));
	}

	public void clearResearch(Level level, String playerName) {
		if (level.isClientSide) {
			clientData.clearResearchFor(playerName);
		} else {
			getResearchData((ServerLevel) level).clearResearchFor(playerName);
			broadcastFull(level);
		}
	}

	public void removeResearch(Level level, String playerName, String research) {
		if (level.isClientSide) {
			clientData.removeResearchFrom(playerName, research);
		} else {
			getResearchData((ServerLevel) level).removeResearchFrom(playerName, research);
			broadcastFull(level);
		}
	}

	public void fillResearch(Level level, String playerName) {
		if (level.isClientSide) {
			clientData.fillResearchFor(playerName);
		} else {
			getResearchData((ServerLevel) level).fillResearchFor(playerName);
			broadcastFull(level);
		}
	}

	public void addResearch(Level level, String playerName, String research) {
		if (level.isClientSide) {
			clientData.addResearchTo(playerName, research);
		} else {
			getResearchData((ServerLevel) level).addResearchTo(playerName, research);
			PacketDistributor.sendToAllPlayers(new PacketResearchUpdate(playerName, research, true, true));
		}
	}

	public boolean hasPlayerCompleted(Level level, String player, String research) {
		if (level.isClientSide) {
			return clientData.hasPlayerCompletedResearch(player, research);
		}
		return getResearchData((ServerLevel) level).hasPlayerCompletedResearch(player, research);
	}

	public boolean addResearchFromNotes(Level level, String player, String research) {
		if (hasPlayerCompleted(level, player, research)) {
			return false;
		}
		addResearch(level, player, research);
		return true;
	}

	/**
	 * AW2 parity: when the note's research is already known, add 1/4 of that goal's
	 * total research time toward the player's current in-progress research.
	 */
	public boolean addProgressFromNotes(Level level, String player, String research) {
		if (level.isClientSide) {
			return false;
		}
		ResearchGoal goal = ResearchRegistry.getResearch(research);
		if (goal == null) {
			return false;
		}
		return getResearchData((ServerLevel) level).addProgress(player, goal.getTotalResearchTime() / 4);
	}

	public Set<String> getCompletedResearch(Level level, String playerName) {
		return getCompletedResearchFor(level, playerName);
	}

	public Set<String> getCompletedResearchFor(Level level, String playerName) {
		if (level.isClientSide) {
			return clientData.getResearchFor(playerName);
		}
		return getResearchData((ServerLevel) level).getResearchFor(playerName);
	}

	public Set<String> getResearchableGoals(Level level, String playerName) {
		if (level.isClientSide) {
			return clientData.getResearchableGoals(playerName);
		}
		return getResearchData((ServerLevel) level).getResearchableGoals(playerName);
	}

	public Optional<String> getInProgressResearch(Level level, String playerName) {
		return getCurrentGoal(level, playerName);
	}

	public Optional<String> getCurrentGoal(Level level, String playerName) {
		if (level.isClientSide) {
			return clientData.getInProgressResearch(playerName);
		}
		return getResearchData((ServerLevel) level).getInProgressResearch(playerName);
	}

	public int getResearchProgress(Level level, String playerName) {
		return getProgress(level, playerName);
	}

	public int getProgress(Level level, String playerName) {
		if (level.isClientSide) {
			return clientData.getResearchProgress(playerName);
		}
		return getResearchData((ServerLevel) level).getResearchProgress(playerName);
	}

	public void setProgress(Level level, String playerName, int progress) {
		if (level.isClientSide) {
			clientData.setCurrentResearchProgress(playerName, progress);
		} else {
			getResearchData((ServerLevel) level).setCurrentResearchProgress(playerName, progress);
		}
	}

	public List<String> getQueuedResearch(Level level, String playerName) {
		return getResearchQueueFor(level, playerName);
	}

	public List<String> getResearchQueueFor(Level level, String playerName) {
		if (level.isClientSide) {
			return clientData.getQueuedResearch(playerName);
		}
		return getResearchData((ServerLevel) level).getQueuedResearch(playerName);
	}

	public void addQueuedResearch(Level level, String playerName, String goal) {
		addQueuedGoal(level, playerName, goal);
	}

	public void addQueuedGoal(Level level, String playerName, String goal) {
		if (level.isClientSide) {
			clientData.addQueuedResearch(playerName, goal);
		} else {
			getResearchData((ServerLevel) level).addQueuedResearch(playerName, goal);
			PacketDistributor.sendToAllPlayers(new PacketResearchUpdate(playerName, goal, true, false));
		}
	}

	public void removeQueuedResearch(Level level, String playerName, String goal) {
		removeQueuedGoal(level, playerName, goal);
	}

	public void removeQueuedGoal(Level level, String playerName, String goal) {
		if (level.isClientSide) {
			clientData.removeQueuedResearch(playerName, goal);
		} else {
			getResearchData((ServerLevel) level).removeQueuedResearch(playerName, goal);
			PacketDistributor.sendToAllPlayers(new PacketResearchUpdate(playerName, goal, false, false));
		}
	}

	public void startResearch(Level level, String playerName, String goal) {
		if (level.isClientSide) {
			clientData.startResearch(playerName, goal);
		} else {
			getResearchData((ServerLevel) level).startResearch(playerName, goal);
			PacketDistributor.sendToAllPlayers(new PacketResearchStart(playerName, goal, true));
		}
	}

	public void finishResearch(Level level, String playerName, String goal) {
		if (level.isClientSide) {
			clientData.finishResearch(playerName, goal);
		} else {
			getResearchData((ServerLevel) level).finishResearch(playerName, goal);
			PacketDistributor.sendToAllPlayers(new PacketResearchStart(playerName, goal, false));
		}
	}

	public boolean addProgress(Level level, String playerName, int amount) {
		if (level.isClientSide) {
			return clientData.addProgress(playerName, amount);
		}
		return getResearchData((ServerLevel) level).addProgress(playerName, amount);
	}

	public void applyClientInit(net.minecraft.nbt.CompoundTag tag) {
		clientData.readFromPacket(tag);
	}

	public ResearchData getClientData() {
		return clientData;
	}

	private void broadcastFull(Level level) {
		if (level instanceof ServerLevel serverLevel) {
			PacketDistributor.sendToAllPlayers(new PacketResearchInit(getResearchData(serverLevel).serializeForPacket()));
		}
	}

	private ResearchData getResearchData(ServerLevel level) {
		return ResearchData.get(level);
	}
}
