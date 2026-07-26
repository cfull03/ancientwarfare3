package com.chrisfull03.ancientwarfare3.npc.ai.faction;

import net.minecraft.entity.ai.EntityAIRestrictSun;
import com.chrisfull03.ancientwarfare3.npc.entity.faction.NpcFaction;

public class NpcAIFactionRestrictSun extends EntityAIRestrictSun {
	private NpcFaction npc;

	public NpcAIFactionRestrictSun(NpcFaction npc) {
		super(npc);
		this.npc = npc;
	}

	@Override
	public boolean shouldExecute() {
		return npc.burnsInSun() && super.shouldExecute();
	}
}
