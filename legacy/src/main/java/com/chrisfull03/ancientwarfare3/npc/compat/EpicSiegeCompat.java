package com.chrisfull03.ancientwarfare3.npc.compat;

import com.chrisfull03.ancientwarfare3.core.compat.ICompat;
import com.chrisfull03.ancientwarfare3.npc.AncientWarfareNPC;
import com.chrisfull03.ancientwarfare3.npc.event.EventHandler;

public class EpicSiegeCompat implements ICompat {
	@Override
	public String getModId() {
		return "epicsiegemod";
	}

	private Class hostileAI;

	@Override
	public void init() {
		try {
			hostileAI = Class.forName("funwayguy.epicsiegemod.ai.ESM_EntityAINearestAttackableTarget");
			EventHandler.INSTANCE.registerAdditionalHostileAICheck(e -> hostileAI.isInstance(e));
		}
		catch (ClassNotFoundException e) {
			AncientWarfareNPC.LOG.error("Unable to find ESM_EntityAINearestAttackableTarget ai class", e);
		}
	}
}
