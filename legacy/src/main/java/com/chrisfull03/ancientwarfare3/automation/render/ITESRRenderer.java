package com.chrisfull03.ancientwarfare3.automation.render;

import codechicken.lib.render.CCRenderState;
import net.minecraftforge.common.property.IExtendedBlockState;

public interface ITESRRenderer {
	void renderTransformedBlockModels(CCRenderState ccrs, IExtendedBlockState state);
}
