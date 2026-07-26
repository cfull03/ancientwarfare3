package com.chrisfull03.ancientwarfare3.npc.ai.faction;

import com.chrisfull03.ancientwarfare3.npc.ai.NpcAIMedicBase;
import com.chrisfull03.ancientwarfare3.npc.entity.faction.NpcFaction;
import com.chrisfull03.ancientwarfare3.npc.entity.faction.attributes.AdditionalAttributes;

public class NpcAIFactionPriest extends NpcAIMedicBase<NpcFaction> {

	public NpcAIFactionPriest(NpcFaction npc) {
		super(npc);
	}

	@Override
	protected boolean isProperSubtype() {
		return true;
	}

	@Override
	protected float getAmountToHealEachTry() {
		return npc.getAdditionalAttributeValue(AdditionalAttributes.HEAL_PER_TRY).orElse(0f);
	}
}
