package com.chrisfull03.ancientwarfare3.core.gamedata;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Minimal AW2 WorldData port — tracks which players have been granted the manual.
 */
public class WorldData extends SavedData {
	public static final String DATA_NAME = "AWWorldData";

	private final Set<UUID> playersGivenManual = new HashSet<>();

	public WorldData() {}

	public static WorldData get(ServerLevel level) {
		return level.getServer().overworld().getDataStorage().computeIfAbsent(
				new Factory<>(WorldData::new, WorldData::load, DataFixTypes.LEVEL),
				DATA_NAME);
	}

	public static WorldData load(CompoundTag tag, HolderLookup.Provider provider) {
		WorldData data = new WorldData();
		CompoundTag awTag = tag.getCompound("AWWorldData");
		ListTag list = awTag.getList("playersGivenManual", Tag.TAG_INT_ARRAY);
		for (int i = 0; i < list.size(); i++) {
			data.playersGivenManual.add(NbtUtils.loadUUID(list.get(i)));
		}
		return data;
	}

	public void addPlayerThatWasGivenManual(Player player) {
		playersGivenManual.add(player.getUUID());
		setDirty();
	}

	public boolean wasPlayerGivenManual(Player player) {
		return playersGivenManual.contains(player.getUUID());
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
		CompoundTag awTag = new CompoundTag();
		ListTag list = new ListTag();
		for (UUID uuid : playersGivenManual) {
			list.add(NbtUtils.createUUID(uuid));
		}
		awTag.put("playersGivenManual", list);
		tag.put("AWWorldData", awTag);
		return tag;
	}
}
