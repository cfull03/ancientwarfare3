package com.chrisfull03.ancientwarfare3.core.upgrade;

import java.util.HashSet;
import java.util.Set;

/**
 * DO NOT CHANGE ENUM ORDERING — worksites persist upgrades by ordinal (AW2 parity).
 */
public enum WorksiteUpgrade {
	SIZE_MEDIUM(new int[] {}, new int[] {}),
	SIZE_LARGE(new int[] {0}, new int[] {0}),
	QUARRY_MEDIUM(new int[] {}, new int[] {}),
	QUARRY_LARGE(new int[] {2}, new int[] {2}),
	ENCHANTED_TOOLS_1(new int[] {}, new int[] {}),
	ENCHANTED_TOOLS_2(new int[] {4}, new int[] {4}),
	TOOL_QUALITY_1(new int[] {}, new int[] {}),
	TOOL_QUALITY_2(new int[] {6}, new int[] {6}),
	TOOL_QUALITY_3(new int[] {6, 7}, new int[] {6, 7}),
	BASIC_CHUNK_LOADER(new int[] {}, new int[] {}),
	QUARRY_CHUNK_LOADER(new int[] {}, new int[] {});

	private final Set<Integer> exclusive = new HashSet<>();
	private final Set<Integer> overrides = new HashSet<>();

	WorksiteUpgrade(int[] exc, int[] ovr) {
		for (int anExc : exc) {
			exclusive.add(anExc);
		}
		for (int anOvr : ovr) {
			overrides.add(anOvr);
		}
	}

	public String unlocalizedName() {
		return "item.ancientwarfare.worksite_upgrade." + ordinal();
	}

	public boolean overrides(WorksiteUpgrade ug) {
		return overrides.contains(ug.ordinal());
	}

	public boolean exclusive(WorksiteUpgrade ug) {
		return exclusive.contains(ug.ordinal());
	}
}
