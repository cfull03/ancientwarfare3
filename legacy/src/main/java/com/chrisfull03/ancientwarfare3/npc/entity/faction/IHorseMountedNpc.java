package com.chrisfull03.ancientwarfare3.npc.entity.faction;

import net.minecraft.entity.EntityLiving;

public interface IHorseMountedNpc {
	boolean isHorseAlive();

	void setHorseKilled();

	EntityLiving instantiateMountedEntity();
}
