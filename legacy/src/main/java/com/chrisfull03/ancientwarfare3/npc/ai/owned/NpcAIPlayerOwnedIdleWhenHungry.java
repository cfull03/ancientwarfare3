package com.chrisfull03.ancientwarfare3.npc.ai.owned;

import com.chrisfull03.ancientwarfare3.npc.ai.NpcAI;
import com.chrisfull03.ancientwarfare3.npc.entity.NpcBase;

public class NpcAIPlayerOwnedIdleWhenHungry extends NpcAI<NpcBase> {

	int moveTimer = 0;

	public NpcAIPlayerOwnedIdleWhenHungry(NpcBase npc) {
		super(npc);
		setMutexBits(MOVE + ATTACK + HUNGRY);
	}

	@Override
	public boolean shouldExecute() {
		return super.shouldExecute() && npc.getAttackTarget() == null && npc.requiresUpkeep() && npc.getFoodRemaining() == 0;
	}

	@Override
	public void startExecuting() {
		npc.addAITask(TASK_IDLE_HUNGRY);
		moveTimer = 0;
		if (npc.hasHome()) {
			returnHome();
		}
	}

	@Override
	public void resetTask() {
		npc.removeAITask(TASK_IDLE_HUNGRY);
	}

	@Override
	public void updateTask() {
		if (npc.hasHome()) {
			moveTimer--;
			if (moveTimer <= 0) {
				returnHome();
				moveTimer = 10;
			}
		}
	}

}
