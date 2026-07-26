package com.chrisfull03.ancientwarfare3.npc.ai.faction;

import net.minecraft.potion.PotionEffect;
import com.chrisfull03.ancientwarfare3.npc.ai.owned.NpcAIPlayerOwnedCommander;
import com.chrisfull03.ancientwarfare3.npc.entity.NpcBase;
import com.chrisfull03.ancientwarfare3.npc.entity.faction.NpcFaction;
import com.chrisfull03.ancientwarfare3.npc.entity.faction.NpcFactionLeader;

import java.util.Locale;

public class NpcAIFactionCommander extends NpcAIPlayerOwnedCommander {

	public NpcAIFactionCommander(NpcFaction npc) {
		super(npc);
		if (npc.getNpcType().toLowerCase(Locale.ENGLISH).endsWith(".elite")) {
			effect = new PotionEffect(effect.getPotion(), effect.getDuration(), 1);
		}
	}

	@Override
	protected boolean isNotCommander(NpcBase npc) {
		return !(npc instanceof NpcFactionLeader);
	}

	@Override
	protected boolean canBeCommanded(NpcBase npc) {
		return npc instanceof NpcFaction && ((NpcFaction) npc).getFaction().equals(((NpcFaction) this.npc).getFaction());
	}
}
