package com.chrisfull03.ancientwarfare3.automation.block;

import net.minecraft.util.StringRepresentable;

public enum TorqueTier implements StringRepresentable {
	LIGHT(0),
	MEDIUM(1),
	HEAVY(2);

	private final int meta;

	TorqueTier(int meta) {
		this.meta = meta;
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase();
	}

	public int getMeta() {
		return meta;
	}

	public static TorqueTier byMetadata(int meta) {
		TorqueTier[] values = values();
		if (meta < 0 || meta >= values.length) {
			return LIGHT;
		}
		return values[meta];
	}
}
