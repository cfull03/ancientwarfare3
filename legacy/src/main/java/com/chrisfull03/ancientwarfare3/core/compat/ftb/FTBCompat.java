package com.chrisfull03.ancientwarfare3.core.compat.ftb;

import com.chrisfull03.ancientwarfare3.core.compat.ICompat;
import com.chrisfull03.ancientwarfare3.core.owner.TeamViewerRegistry;

public class FTBCompat implements ICompat {
	@Override
	public String getModId() {
		return "ftblib";
	}

	@Override
	public void init() {
		TeamViewerRegistry.registerTeamViewer(new FTBTeamViewer());
	}
}
