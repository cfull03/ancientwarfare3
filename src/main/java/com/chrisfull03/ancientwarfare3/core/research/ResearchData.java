package com.chrisfull03.ancientwarfare3.core.research;

import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ResearchData extends SavedData {
	public static final String DATA_NAME = "AWResearchData";

	private final HashMap<String, ResearchEntry> playerResearchEntries = new HashMap<>();

	public ResearchData() {}

	public static ResearchData get(ServerLevel level) {
		return level.getServer().overworld().getDataStorage().computeIfAbsent(
				new Factory<>(ResearchData::new, ResearchData::load, DataFixTypes.LEVEL),
				DATA_NAME);
	}

	public static ResearchData load(CompoundTag tag, HolderLookup.Provider provider) {
		ResearchData data = new ResearchData();
		data.load(tag);
		return data;
	}

	public void onPlayerLogin(Player player) {
		String name = player.getGameProfile().getName();
		if (!playerResearchEntries.containsKey(name)) {
			playerResearchEntries.put(name, new ResearchEntry());
			setDirty();
		}
	}

	private void load(CompoundTag tag) {
		playerResearchEntries.clear();
		ListTag entryList = tag.getList("entryList", Tag.TAG_COMPOUND);
		for (int i = 0; i < entryList.size(); i++) {
			CompoundTag entryTag = entryList.getCompound(i);
			ResearchEntry entry = new ResearchEntry();
			String name = entryTag.getString("playerName");
			entry.readFromNBT(entryTag);
			playerResearchEntries.put(name, entry);
		}
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
		ListTag entryList = new ListTag();
		for (String name : playerResearchEntries.keySet()) {
			CompoundTag entryTag = new CompoundTag();
			entryTag.putString("playerName", name);
			playerResearchEntries.get(name).writeToNBT(entryTag);
			entryList.add(entryTag);
		}
		tag.put("entryList", entryList);
		return tag;
	}

	public CompoundTag serializeForPacket() {
		CompoundTag tag = new CompoundTag();
		ListTag entryList = new ListTag();
		for (String name : playerResearchEntries.keySet()) {
			CompoundTag entryTag = new CompoundTag();
			entryTag.putString("playerName", name);
			playerResearchEntries.get(name).writeToNBT(entryTag);
			entryList.add(entryTag);
		}
		tag.put("entryList", entryList);
		return tag;
	}

	public void readFromPacket(CompoundTag tag) {
		load(tag);
	}

	public void removeResearchFrom(String playerName, String research) {
		if (playerResearchEntries.containsKey(playerName)) {
			playerResearchEntries.get(playerName).removeResearch(research);
			setDirty();
		}
	}

	public void clearResearchFor(String playerName) {
		if (playerResearchEntries.containsKey(playerName)) {
			playerResearchEntries.get(playerName).clearResearch();
			setDirty();
		}
	}

	public void fillResearchFor(String playerName) {
		if (playerResearchEntries.containsKey(playerName)) {
			playerResearchEntries.get(playerName).fillResearch();
			setDirty();
		}
	}

	public Set<String> getResearchableGoals(String playerName) {
		if (playerResearchEntries.containsKey(playerName)) {
			return getResearchableGoalsFor(playerResearchEntries.get(playerName));
		}
		return Collections.emptySet();
	}

	private static Set<String> getResearchableGoalsFor(ResearchEntry researchEntry) {
		Set<String> totalKnowledge = new HashSet<>();
		totalKnowledge.addAll(researchEntry.getCompletedResearch());
		totalKnowledge.addAll(researchEntry.getQueuedResearch());
		researchEntry.getCurrentResearch().ifPresent(totalKnowledge::add);
		Set<String> researchableGoals = new HashSet<>();
		for (ResearchGoal goal : ResearchRegistry.getAllResearchGoals()) {
			if (totalKnowledge.contains(goal.getName())) {
				continue;
			}
			if (goal.canResearch(totalKnowledge)) {
				researchableGoals.add(goal.getName());
			}
		}
		return researchableGoals;
	}

	public Set<String> getResearchFor(String playerName) {
		if (playerResearchEntries.containsKey(playerName)) {
			return playerResearchEntries.get(playerName).getCompletedResearch();
		}
		return Collections.emptySet();
	}

	public void addResearchTo(String playerName, String research) {
		playerResearchEntries.computeIfAbsent(playerName, n -> new ResearchEntry()).addResearch(research);
		setDirty();
	}

	public boolean hasPlayerCompletedResearch(String playerName, String research) {
		return playerResearchEntries.containsKey(playerName)
				&& playerResearchEntries.get(playerName).knowsResearch(research);
	}

	public Optional<String> getInProgressResearch(String playerName) {
		if (playerResearchEntries.containsKey(playerName)) {
			return playerResearchEntries.get(playerName).getCurrentResearch();
		}
		return Optional.empty();
	}

	public int getResearchProgress(String playerName) {
		if (playerResearchEntries.containsKey(playerName)) {
			return playerResearchEntries.get(playerName).getResearchProgress();
		}
		return 0;
	}

	public void startResearch(String playerName, String goal) {
		if (playerResearchEntries.containsKey(playerName)) {
			playerResearchEntries.get(playerName).startResearch(goal);
			setDirty();
		}
	}

	public void finishResearch(String playerName, String goal) {
		if (playerResearchEntries.containsKey(playerName)) {
			playerResearchEntries.get(playerName).finishResearch(goal);
			setDirty();
		}
	}

	public void setCurrentResearchProgress(String playerName, int progress) {
		if (playerResearchEntries.containsKey(playerName)) {
			playerResearchEntries.get(playerName).setResearchProgress(progress);
			setDirty();
		}
	}

	public void addQueuedResearch(String playerName, String goal) {
		if (playerResearchEntries.containsKey(playerName)) {
			playerResearchEntries.get(playerName).addQueuedResearch(goal);
			setDirty();
		}
	}

	public void removeQueuedResearch(String playerName, String goal) {
		if (playerResearchEntries.containsKey(playerName)) {
			playerResearchEntries.get(playerName).removeQueuedResearch(goal);
			setDirty();
		}
	}

	public List<String> getQueuedResearch(String playerName) {
		if (playerResearchEntries.containsKey(playerName)) {
			return playerResearchEntries.get(playerName).getResearchQueue();
		}
		return Collections.emptyList();
	}

	public boolean addProgress(String playerName, int amount) {
		boolean ret = false;
		if (playerResearchEntries.containsKey(playerName)) {
			ret = playerResearchEntries.get(playerName).addProgress(amount);
			setDirty();
		}
		return ret;
	}

	public boolean hasResearchStarted(String playerName) {
		return playerResearchEntries.containsKey(playerName)
				&& playerResearchEntries.get(playerName).hasResearchStarted();
	}

	public static final class ResearchEntry {
		private String currentResearch = null;
		private int currentProgress = -1;
		private final Set<String> completedResearch = new HashSet<>();
		private final List<String> queuedResearch = new ArrayList<>();

		boolean knowsResearch(String researchName) {
			return completedResearch.contains(researchName);
		}

		public Optional<String> getCurrentResearch() {
			return Optional.ofNullable(currentResearch);
		}

		private void resetCurrentResearch() {
			currentResearch = null;
		}

		public void setCurrentResearch(String currentResearch) {
			if (currentResearch == null || currentResearch.isEmpty()) {
				return;
			}
			this.currentResearch = currentResearch;
		}

		public boolean addProgress(int amount) {
			Optional<String> curResearch = getCurrentResearch();
			if (curResearch.isPresent()) {
				currentProgress += amount;
				ResearchGoal goal = ResearchRegistry.getResearch(curResearch.get());
				if (goal != null && currentProgress >= goal.getTotalResearchTime()) {
					finishResearch(curResearch.get());
				}
				return true;
			}
			return false;
		}

		public void finishResearch(String researchName) {
			if (getCurrentResearch().map(r -> r.equals(researchName)).orElse(false)) {
				completedResearch.add(researchName);
				currentProgress = -1;
				resetCurrentResearch();
			}
		}

		public void startResearch(String goal) {
			if (getCurrentResearch().isPresent() || !queuedResearch.contains(goal)) {
				return;
			}
			queuedResearch.remove(goal);
			setCurrentResearch(goal);
			currentProgress = 0;
		}

		public boolean hasResearchStarted() {
			return currentProgress >= 0 && getCurrentResearch().isPresent();
		}

		void setResearchProgress(int progress) {
			this.currentProgress = progress;
		}

		int getResearchProgress() {
			return currentProgress;
		}

		void addResearch(String researchName) {
			completedResearch.add(researchName);
			queuedResearch.remove(researchName);
			if (getCurrentResearch().map(r -> r.equals(researchName)).orElse(false)) {
				resetCurrentResearch();
				currentProgress = -1;
			}
		}

		void removeResearch(String researchName) {
			completedResearch.remove(researchName);
		}

		void clearResearch() {
			completedResearch.clear();
			currentProgress = -1;
			resetCurrentResearch();
			queuedResearch.clear();
		}

		void fillResearch() {
			completedResearch.clear();
			currentProgress = -1;
			resetCurrentResearch();
			queuedResearch.clear();
			for (ResearchGoal g : ResearchRegistry.getAllResearchGoals()) {
				completedResearch.add(g.getName());
			}
		}

		void addQueuedResearch(String researchName) {
			if (!queuedResearch.contains(researchName)) {
				queuedResearch.add(researchName);
			}
		}

		List<String> getResearchQueue() {
			return queuedResearch;
		}

		void writeToNBT(CompoundTag tag) {
			if (currentResearch != null) {
				tag.putString("currentResearch", currentResearch);
			}
			tag.putInt("currentProgress", currentProgress);
			ListTag completed = new ListTag();
			for (String research : completedResearch) {
				completed.add(StringTag.valueOf(research));
			}
			tag.put("completedResearch", completed);
			ListTag queued = new ListTag();
			for (String research : queuedResearch) {
				queued.add(StringTag.valueOf(research));
			}
			tag.put("queuedResearch", queued);
		}

		void readFromNBT(CompoundTag tag) {
			if (tag.contains("currentResearch") && ResearchRegistry.researchExists(tag.getString("currentResearch"))) {
				currentResearch = tag.getString("currentResearch");
			}
			currentProgress = tag.getInt("currentProgress");
			completedResearch.clear();
			ListTag completed = tag.getList("completedResearch", Tag.TAG_STRING);
			for (int i = 0; i < completed.size(); i++) {
				String name = completed.getString(i);
				if (ResearchRegistry.researchExists(name)) {
					completedResearch.add(name);
				}
			}
			queuedResearch.clear();
			ListTag queued = tag.getList("queuedResearch", Tag.TAG_STRING);
			for (int i = 0; i < queued.size(); i++) {
				String name = queued.getString(i);
				if (ResearchRegistry.researchExists(name)) {
					queuedResearch.add(name);
				}
			}
		}

		void removeQueuedResearch(String goal) {
			if (!queuedResearch.contains(goal)) {
				return;
			}
			List<String> goalsToValidate = new ArrayList<>();
			Iterator<String> it = queuedResearch.iterator();
			boolean found = false;
			while (it.hasNext()) {
				String exam = it.next();
				if (found) {
					goalsToValidate.add(exam);
					it.remove();
				} else if (exam.equals(goal)) {
					found = true;
					it.remove();
				}
			}
			Set<String> totalResearch = new HashSet<>();
			totalResearch.addAll(completedResearch);
			totalResearch.addAll(queuedResearch);
			getCurrentResearch().ifPresent(totalResearch::add);
			for (String g1 : goalsToValidate) {
				ResearchGoal g = ResearchRegistry.getResearch(g1);
				if (g != null && g.canResearch(totalResearch)) {
					totalResearch.add(g1);
					queuedResearch.add(g1);
				}
			}
		}

		public Set<String> getCompletedResearch() {
			return completedResearch;
		}

		public List<String> getQueuedResearch() {
			return queuedResearch;
		}
	}
}
