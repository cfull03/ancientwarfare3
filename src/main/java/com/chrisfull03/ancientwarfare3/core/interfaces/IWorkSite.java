package com.chrisfull03.ancientwarfare3.core.interfaces;

import net.minecraft.world.entity.player.Player;

/**
 * Minimal Core worksite API ported from AW2.
 * Full Automation upgrades / torque wiring stay deferred; hammers and quills only need
 * {@link #hasWork()}, {@link #addEnergyFromPlayer(Player)}, and {@link #getWorkType()}.
 */
public interface IWorkSite {
	boolean hasWork();

	void addEnergyFromPlayer(Player player);

	WorkType getWorkType();

	enum WorkType {
		MINING("work_type.mining"),
		FARMING("work_type.farming"),
		FORESTRY("work_type.forestry"),
		CRAFTING("work_type.crafting"),
		RESEARCH("work_type.research"),
		NONE("work_type.none");

		public final String regName;

		WorkType(String regName) {
			this.regName = regName;
		}
	}
}
