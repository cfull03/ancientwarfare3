package com.chrisfull03.ancientwarfare3.npc.ai.owned;

import net.minecraft.entity.passive.AbstractHorse;
import com.chrisfull03.ancientwarfare3.npc.ai.NpcAIRideHorse;
import com.chrisfull03.ancientwarfare3.npc.entity.NpcPlayerOwned;

public class NpcAIPlayerOwnedRideHorse extends NpcAIRideHorse<NpcPlayerOwned> {
	private boolean saddled = false;

	public NpcAIPlayerOwnedRideHorse(NpcPlayerOwned npc) {
		super(npc, 1.0);
	}

	@Override
	public void updateTask() {
		if (horse != npc.getRidingEntity() && horse != null) {
			onDismountHorse();
			horse = null;
		}
	}

	@Override
	public void resetTask() {
		if (horse != null) {
			onDismountHorse();
		}
		horse = null;
	}

	@Override
	protected void onMountHorse() {
		if (horse instanceof AbstractHorse) {
			saddled = ((AbstractHorse) horse).isHorseSaddled();
		}
		super.onMountHorse();
	}

	@Override
	protected void onDismountHorse() {
		super.onDismountHorse();
		if (horse instanceof AbstractHorse) {
			((AbstractHorse) horse).setHorseSaddled(saddled);
		}
	}
}
