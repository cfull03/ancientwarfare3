package com.chrisfull03.ancientwarfare3.automation.render;

import net.minecraftforge.common.property.IExtendedBlockState;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.multiblock.TileFlywheelStorage;

import static com.chrisfull03.ancientwarfare3.automation.render.property.AutomationProperties.*;

public class FlywheelStorageAnimationRenderer extends BaseAnimationRenderer<TileFlywheelStorage> {

	public FlywheelStorageAnimationRenderer() {
		super(FlywheelStorageRenderer.INSTANCE);
	}

	@Override
	protected IExtendedBlockState handleState(TileFlywheelStorage te, float partialTicks, IExtendedBlockState state) {
		state = state.withProperty(DYNAMIC, true);
		state = state.withProperty(IS_CONTROL, te.isControl);
		state = state.withProperty(WIDTH, te.setWidth);
		state = state.withProperty(HEIGHT, te.setHeight);
		state = state.withProperty(ROTATION, (float) te.rotation);

		return state;
	}
}
