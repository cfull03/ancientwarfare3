package com.chrisfull03.ancientwarfare3.npc.container;

import com.chrisfull03.ancientwarfare3.npc.skin.NpcSkinSettings;

public interface ISkinSettingsContainer {
	void handleNpcSkinUpdate();

	NpcSkinSettings getSkinSettings();

	void setSkinSettings(NpcSkinSettings skinSettings);
}
