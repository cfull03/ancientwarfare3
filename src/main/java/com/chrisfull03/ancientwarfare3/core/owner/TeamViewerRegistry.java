package com.chrisfull03.ancientwarfare3.core.owner;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class TeamViewerRegistry {
	private static final Set<ITeamViewer> TEAM_VIEWERS = new HashSet<>();

	static {
		TEAM_VIEWERS.add(new ScoreboardTeamViewer());
	}

	private TeamViewerRegistry() {}

	public static void registerTeamViewer(ITeamViewer teamViewer) {
		TEAM_VIEWERS.add(teamViewer);
	}

	public static boolean areTeamMates(Level level, UUID player1, UUID player2, String playerName1, String playerName2) {
		for (ITeamViewer teamViewer : TEAM_VIEWERS) {
			if (teamViewer.areTeamMates(level, player1, player2, playerName1, playerName2)) {
				return true;
			}
		}
		return false;
	}

	public static boolean areFriendly(Level level, UUID player1, @Nullable UUID player2, String playerName1, String playerName2) {
		for (ITeamViewer teamViewer : TEAM_VIEWERS) {
			if (teamViewer.areFriendly(level, player1, player2, playerName1, playerName2)) {
				return true;
			}
		}
		return false;
	}

	public static Set<ResourceLocation> getPlayerTeamNames(Level level, UUID playerUUID, String playerName) {
		Set<ResourceLocation> ret = new HashSet<>();
		TEAM_VIEWERS.forEach(v -> ret.addAll(v.getPlayerTeamNames(level, playerUUID, playerName)));
		return ret;
	}
}
