package com.chrisfull03.ancientwarfare3.core.owner;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class Owner {
	public static final Owner EMPTY = new Owner();

	private static final String OWNER_NAME_TAG = "ownerName";
	private static final String OWNER_ID_MOST = "ownerIdMost";
	private static final String OWNER_ID_LEAST = "ownerIdLeast";

	private final UUID uuid;
	private final String name;

	private Owner() {
		this(new UUID(0, 0), "");
	}

	private Owner(UUID uuid, String name) {
		this.uuid = uuid;
		this.name = name;
	}

	public Owner(Player player) {
		this(player.getUUID(), player.getGameProfile().getName());
	}

	public Owner(FriendlyByteBuf buffer) {
		this(new UUID(buffer.readLong(), buffer.readLong()), buffer.readUtf());
	}

	public Owner(Level level, String name) {
		Player player = level.getServer() != null ? level.getServer().getPlayerList().getPlayerByName(name) : null;
		this.uuid = player != null ? player.getUUID() : new UUID(0, 0);
		this.name = name;
	}

	public boolean isOwnerOrSameTeamOrFriend(@Nullable Entity entity) {
		if (entity instanceof IOwnable ownable) {
			Owner owner = ownable.getOwner();
			return isOwnerOrSameTeamOrFriend(entity.level(), owner.getUUID(), owner.getName());
		}
		if (entity instanceof OwnableEntity ownable && ownable.getOwner() != null) {
			Entity owner = ownable.getOwner();
			return isOwnerOrSameTeamOrFriend(entity.level(), owner.getUUID(), owner.getName().getString());
		}
		return entity != null && isOwnerOrSameTeamOrFriend(entity.level(), entity.getUUID(), entity.getName().getString());
	}

	public boolean isOwnerOrSameTeamOrFriend(Level level, @Nullable UUID playerId, String playerName) {
		return TeamViewerRegistry.areFriendly(level, uuid, playerId, name, playerName);
	}

	public String getName() {
		return name;
	}

	public UUID getUUID() {
		return uuid;
	}

	public void serializeToBuffer(FriendlyByteBuf buffer) {
		buffer.writeLong(uuid.getMostSignificantBits());
		buffer.writeLong(uuid.getLeastSignificantBits());
		buffer.writeUtf(name);
	}

	public CompoundTag serializeToNBT(CompoundTag tag) {
		if (this == EMPTY) {
			return tag;
		}
		tag.putString(OWNER_NAME_TAG, name);
		tag.putLong(OWNER_ID_MOST, uuid.getMostSignificantBits());
		tag.putLong(OWNER_ID_LEAST, uuid.getLeastSignificantBits());
		return tag;
	}

	public static Owner deserializeFromNBT(CompoundTag tag) {
		if (tag.contains(OWNER_NAME_TAG)) {
			UUID id = new UUID(tag.getLong(OWNER_ID_MOST), tag.getLong(OWNER_ID_LEAST));
			return new Owner(id, tag.getString(OWNER_NAME_TAG));
		}
		return Owner.EMPTY;
	}

	public boolean playerHasCommandPermissions(Level level, UUID playerId, String playerName) {
		return this != Owner.EMPTY && TeamViewerRegistry.areTeamMates(level, uuid, playerId, name, playerName);
	}
}
